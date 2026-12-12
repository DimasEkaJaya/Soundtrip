package com.example.aplikasieventkonser;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminReportActivity extends AppCompatActivity {

    private static final String TAG = "AdminReportActivity";
    private static final String URL_REPORT = Config.URL_ADMIN_REPORT;

    private TextView tvTotalTicket, tvTotalCancel, tvTotalRevenue, tvStartDate, tvEndDate, tvEmpty;
    private Button btnFilter, btnReset, btnExportPdf, btnExportExcel;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private AdminReportAdapter adapter;
    private final List<AdminReportModel> reportList = new ArrayList<>();
    private RequestQueue requestQueue;

    private String startDate = "";
    private String endDate = "";
    private final SimpleDateFormat displayDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat apiDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    private final ActivityResultLauncher<Intent> savePdfLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    generatePdf(result.getData().getData());
                }
            }
    );

    private final ActivityResultLauncher<Intent> saveExcelLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    generateExcel(result.getData().getData());
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_report);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        requestQueue = Volley.newRequestQueue(this);
        initViews();
        loadReport("", "");
    }

    private void initViews() {
        tvTotalTicket = findViewById(R.id.tv_total_ticket);
        tvTotalCancel = findViewById(R.id.tv_total_cancel);
        tvTotalRevenue = findViewById(R.id.tv_total_revenue);
        tvStartDate = findViewById(R.id.tv_start_date);
        tvEndDate = findViewById(R.id.tv_end_date);
        tvEmpty = findViewById(R.id.tv_empty);
        btnFilter = findViewById(R.id.btn_filter);
        btnReset = findViewById(R.id.btn_reset);
        btnExportPdf = findViewById(R.id.btn_export_pdf);
        btnExportExcel = findViewById(R.id.btn_export_excel);
        recyclerView = findViewById(R.id.recycler_view);
        progressBar = findViewById(R.id.progress_bar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminReportAdapter(this);
        recyclerView.setAdapter(adapter);

        tvStartDate.setOnClickListener(v -> showDatePicker(true));
        tvEndDate.setOnClickListener(v -> showDatePicker(false));
        btnFilter.setOnClickListener(v -> {
            if (startDate.isEmpty() || endDate.isEmpty()) {
                Toast.makeText(this, "Pilih rentang tanggal lengkap", Toast.LENGTH_SHORT).show();
                return;
            }
            loadReport(startDate, endDate);
        });

        btnReset.setOnClickListener(v -> {
            startDate = "";
            endDate = "";
            tvStartDate.setText(R.string.label_start_date);
            tvEndDate.setText(R.string.label_end_date);
            loadReport("", "");
        });

        btnExportPdf.setOnClickListener(v -> startExport("application/pdf", ".pdf", savePdfLauncher));
        btnExportExcel.setOnClickListener(v -> startExport("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", ".xlsx", saveExcelLauncher));
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth);
            String dateApi = apiDateFormat.format(selected.getTime());
            String dateDisplay = displayDateFormat.format(selected.getTime());
            if (isStartDate) {
                startDate = dateApi;
                tvStartDate.setText(dateDisplay);
            } else {
                endDate = dateApi;
                tvEndDate.setText(dateDisplay);
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadReport(String start, String end) {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);

        if (getSupportActionBar() != null) {
            if (!start.isEmpty() && !end.isEmpty()) {
                getSupportActionBar().setSubtitle("Periode: " + start + " s/d " + end);
            } else {
                getSupportActionBar().setSubtitle("Semua Transaksi");
            }
        }

        StringRequest request = new StringRequest(Request.Method.POST, URL_REPORT,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    parseResponse(response);
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Gagal memuat data");
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("start_date", start);
                params.put("end_date", end);
                return params;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(20000, 1, 1.0f));
        requestQueue.add(request);
    }

    private void parseResponse(String response) {
        reportList.clear();
        int sold = 0, cancelled = 0;
        double revenue = 0;
        try {
            JSONObject json = new JSONObject(response);
            JSONArray array = json.optJSONArray("data");
            if (array != null) {
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);
                    AdminReportModel m = new AdminReportModel(
                            o.optString("invoice_number", o.optString("ticket_code", "INV")),
                            o.optString("fullname", "-"),
                            o.optString("email", "-"),
                            o.optString("event_title", "-"),
                            o.optString("created_at", "-"),
                            o.optString("status", "ACTIVE"),
                            o.optString("user_id", "0"),
                            o.optString("ticket_code", "-"),
                            o.optInt("quantity", 0),
                            o.optDouble("total_price", 0.0),
                            o.optDouble("refund_amount", 0.0),
                            o.optString("cancelled_at", "-")
                    );
                    String s = m.getStatus().toUpperCase(Locale.ROOT);
                    if (s.contains("CANCEL") || s.equals("INACTIVE")) {
                        cancelled += m.getQuantity();
                    } else {
                        sold += m.getQuantity();
                        revenue += m.getTotalPrice();
                    }
                    reportList.add(m);
                }
            }
            adapter.setData(reportList);
            tvTotalTicket.setText(String.valueOf(sold));
            tvTotalCancel.setText(String.valueOf(cancelled));
            tvTotalRevenue.setText(formatRupiah(revenue));
            recyclerView.setVisibility(reportList.isEmpty() ? View.GONE : View.VISIBLE);
            tvEmpty.setVisibility(reportList.isEmpty() ? View.VISIBLE : View.GONE);
        } catch (JSONException e) {
            Log.e(TAG, "Parse error", e);
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("Format data server tidak valid");
        }
    }

    private String formatRupiah(double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        DecimalFormatSymbols symbols = ((DecimalFormat) formatter).getDecimalFormatSymbols();
        symbols.setCurrencySymbol("Rp ");
        ((DecimalFormat) formatter).setDecimalFormatSymbols(symbols);
        return formatter.format(amount);
    }

    private void startExport(String type, String ext, ActivityResultLauncher<Intent> launcher) {
        if (reportList.isEmpty()) {
            Toast.makeText(this, "Data kosong", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(type);
        intent.putExtra(Intent.EXTRA_TITLE, "Laporan_" + System.currentTimeMillis() + ext);
        launcher.launch(intent);
    }

    private void generatePdf(Uri uri) {
        try {
            PdfDocument doc = new PdfDocument();
            PdfDocument.PageInfo pi = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page p = doc.startPage(pi);
            Canvas c = p.getCanvas();
            Paint paint = new Paint();
            paint.setTextSize(14f);
            paint.setFakeBoldText(true);
            c.drawText("Laporan Penjualan Soundtrip", 20, 40, paint);
            paint.setFakeBoldText(false);
            paint.setTextSize(10f);
            int y = 80;
            for (AdminReportModel m : reportList) {
                if (y > 800) break;
                c.drawText(m.getInvoiceNumber() + " | " + m.getFullname() + " | " + formatRupiah(m.getTotalPrice()), 20, y, paint);
                y += 20;
            }
            doc.finishPage(p);
            OutputStream os = getContentResolver().openOutputStream(uri);
            if (os != null) {
                doc.writeTo(os);
                os.close();
            }
            doc.close();
            Toast.makeText(this, "PDF Berhasil", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "PDF Error", e);
        }
    }

    private void generateExcel(Uri uri) {
        try (Workbook wb = new XSSFWorkbook(); OutputStream os = getContentResolver().openOutputStream(uri)) {
            Sheet s = wb.createSheet("Report");
            Row headerRow = s.createRow(0);
            String[] headers = {"Invoice", "Customer", "Event", "Qty", "Total", "Status"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            int rowIdx = 1;
            for (AdminReportModel m : reportList) {
                Row row = s.createRow(rowIdx++);
                row.createCell(0).setCellValue(m.getInvoiceNumber());
                row.createCell(1).setCellValue(m.getFullname());
                row.createCell(2).setCellValue(m.getEventTitle());
                row.createCell(3).setCellValue(m.getQuantity());
                row.createCell(4).setCellValue(m.getTotalPrice());
                row.createCell(5).setCellValue(m.getStatus());
            }
            if (os != null) {
                wb.write(os);
            }
            Toast.makeText(this, "Excel Berhasil", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e(TAG, "Excel Error", e);
        }
    }
}