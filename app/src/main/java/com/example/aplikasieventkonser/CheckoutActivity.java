package com.example.aplikasieventkonser;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CheckoutActivity extends AppCompatActivity {

    private TextView txtCheckoutCategory;
    private TextView txtCheckoutTitle;
    private TextView txtCheckoutLocation;
    private TextView txtCheckoutPrice;
    private TextView txtQuantity;
    private TextView txtStock;

    private RadioButton radioQRIS;
    private RadioButton radioVA;

    private CardView methodQRIS;
    private CardView methodVA;

    private int quantity = 1;
    private int price = 0;
    private int stock = 0;

    private String selectedPayment = "QRIS";

    private String eventId = "";
    private int userId = 0;

    private String title = "";
    private String location = "";
    private String category = "";

    private static final String TAG = "CheckoutActivity";
    private static final String URL_CREATE_TICKET = Config.URL_CREATE_TICKET;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        initViews();
        getIntentData();
        setupPaymentMethod();
        setupQuantityButtons();
        updateTotalPrice();

        ImageView btnBack = findViewById(R.id.btnBackCheckout);
        btnBack.setOnClickListener(v -> finish());

        findViewById(R.id.btnPayNow).setOnClickListener(v -> {
            if (userId == 0) {
                Toast.makeText(this, "Silakan login ulang!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (stock <= 0) {
                Toast.makeText(this, "Tiket sudah habis", Toast.LENGTH_SHORT).show();
                return;
            }

            createTicket();
        });
    }

    private void initViews() {
        txtCheckoutCategory = findViewById(R.id.txtCheckoutCategory);
        txtCheckoutTitle = findViewById(R.id.txtCheckoutTitle);
        txtCheckoutLocation = findViewById(R.id.txtCheckoutLocation);
        txtCheckoutPrice = findViewById(R.id.txtCheckoutPrice);
        txtQuantity = findViewById(R.id.txtQuantity);
        txtStock = findViewById(R.id.txtStock);

        radioQRIS = findViewById(R.id.radioQRIS);
        radioVA = findViewById(R.id.radioVA);

        methodQRIS = findViewById(R.id.methodQRIS);
        methodVA = findViewById(R.id.methodVA);
    }

    private void getIntentData() {
        SharedPreferences pref = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        userId = pref.getInt("user_id", 0);

        Intent intent = getIntent();
        EventModel event = (EventModel) intent.getSerializableExtra("event_data");

        if (event != null) {
            eventId = event.id != null ? event.id : "";
            title = event.title != null ? event.title : "-";
            location = event.location != null ? event.location : "-";
            category = event.category != null ? event.category : "-";

            price = parsePrice(event.price);
            stock = parseIntSafe(event.stock);

            txtCheckoutTitle.setText(title);
            txtCheckoutLocation.setText(location);
            txtCheckoutCategory.setText(category);
            txtStock.setText("Sisa tiket: " + stock);
            txtQuantity.setText(String.valueOf(quantity));
            return;
        }

        eventId = intent.getStringExtra("event_id");
        title = intent.getStringExtra("title");
        location = intent.getStringExtra("location");
        category = intent.getStringExtra("category");

        price = intent.getIntExtra("price", 0);
        stock = intent.getIntExtra("stock", 0);

        if (title != null) txtCheckoutTitle.setText(title);
        if (location != null) txtCheckoutLocation.setText(location);
        if (category != null) txtCheckoutCategory.setText(category);

        txtStock.setText("Sisa tiket: " + stock);
        txtQuantity.setText(String.valueOf(quantity));
    }

    private void setupPaymentMethod() {
        radioQRIS.setChecked(true);

        methodQRIS.setOnClickListener(v -> {
            selectedPayment = "QRIS";
            radioQRIS.setChecked(true);
            radioVA.setChecked(false);
        });

        methodVA.setOnClickListener(v -> {
            selectedPayment = "VA";
            radioQRIS.setChecked(false);
            radioVA.setChecked(true);
        });
    }

    private void setupQuantityButtons() {
        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            if (quantity < stock) {
                quantity++;
                txtQuantity.setText(String.valueOf(quantity));
                updateTotalPrice();
            } else {
                Toast.makeText(this, "Stok tiket tidak mencukupi", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnMinus).setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                txtQuantity.setText(String.valueOf(quantity));
                updateTotalPrice();
            }
        });
    }

    private void updateTotalPrice() {
        int total = quantity * price;
        txtCheckoutPrice.setText("Rp " + String.format(Locale.getDefault(), "%,d", total));
    }

    private void createTicket() {
        StringRequest request = new StringRequest(
                Request.Method.POST,
                URL_CREATE_TICKET,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        String status = obj.optString("status", "error");

                        if ("success".equals(status)) {
                            Toast.makeText(this, "Pembayaran berhasil", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(CheckoutActivity.this, QrActivity.class);
                            intent.putExtra("nama", obj.optString("event_title", "-"));
                            intent.putExtra("tanggal", obj.optString("event_date", "-"));
                            intent.putExtra("lokasi", obj.optString("event_location", "-"));
                            intent.putExtra("TICKET_CODE", obj.optString("ticket_code", "-"));
                            intent.putExtra("EVENT_ID", parseIntSafe(eventId));
                            intent.putExtra("QUANTITY", quantity);

                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, obj.optString("message", "Gagal"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Response error", e);
                        Toast.makeText(this, "Response error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Koneksi gagal", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("user_id", String.valueOf(userId));
                p.put("event_id", eventId);
                p.put("quantity", String.valueOf(quantity));
                p.put("payment_method", selectedPayment);
                return p;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private int parsePrice(String value) {
        if (value == null) return 0;
        String digits = value.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0;

        try {
            return Integer.parseInt(digits);
        } catch (Exception e) {
            return 0;
        }
    }

    private int parseIntSafe(String value) {
        if (value == null) return 0;
        try {
            return Integer.parseInt(value.replaceAll("[^0-9-]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private int parseIntSafe(String value, int fallback) {
        int result = parseIntSafe(value);
        return result == 0 ? fallback : result;
    }

    private int parseIntSafe(Object value) {
        if (value == null) return 0;
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }
}
