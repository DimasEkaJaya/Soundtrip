package com.example.aplikasieventkonser;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.webkit.MimeTypeMap;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddEventActivity extends AppCompatActivity {

    private static final String TAG = "AddEventActivity";

    private EditText etTitle, etArtist, etPrice, etDate,
            etTime, etLocation, etCategory,
            etDesc, etImg, etStock;
    private Spinner spStatus;

    private MaterialButton btnSave, btnPickImage;
    private ImageView btnClose, imgPreviewEvent;

    private String eventId = "";
    private boolean isEditMode = false;

    private String selectedImageBase64 = "";
    private String selectedImageName = "";

    private boolean isFormattingPrice = false;

    private static final String URL_MANAGE = Config.URL_MANAGE_EVENTS;
    private static final String URL_UPLOADS = Config.URL_UPLOADS;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            handleSelectedImage(uri);
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_add_event);

        initViews();
        setupStatusSpinner();
        setupPriceFormatter();

        etDate.setFocusable(false);
        etDate.setClickable(true);

        etDate.setOnClickListener(v -> showDatePicker());

        btnClose.setOnClickListener(v -> finish());

        btnPickImage.setOnClickListener(v ->
                pickImageLauncher.launch("image/*"));

        if (getIntent().hasExtra("event_data")) {

            isEditMode = true;

            EventModel model =
                    (EventModel) getIntent().getSerializableExtra("event_data");

            if (model != null) {

                eventId = model.id;

                etTitle.setText(model.title);
                etArtist.setText(model.artist);

                formatExistingPrice(model.price);

                etDate.setText(model.date);
                etTime.setText(model.time);
                etLocation.setText(model.location);
                etCategory.setText(model.category);
                etDesc.setText(model.description);
                etImg.setText(model.image_name);
                etStock.setText(model.stock);
                
                if (model.status != null) {
                    if (model.status.equalsIgnoreCase("inactive")) {
                        spStatus.setSelection(1);
                    } else {
                        spStatus.setSelection(0);
                    }
                }

                loadPreviewFromImageName(model.image_name);

                btnSave.setText("UPDATE DATA EVENT");
            }
        }

        btnSave.setOnClickListener(v -> {
            if (validateInput()) {
                saveToDatabase();
            }
        });
    }

    private void initViews() {

        etTitle = findViewById(R.id.etTitle);
        etArtist = findViewById(R.id.etArtist);
        etPrice = findViewById(R.id.etPrice);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        etLocation = findViewById(R.id.etLocation);
        etCategory = findViewById(R.id.etCategory);
        etDesc = findViewById(R.id.etDescription);
        etImg = findViewById(R.id.etImageName);
        etStock = findViewById(R.id.etStock);
        spStatus = findViewById(R.id.spStatus);

        btnSave = findViewById(R.id.btnSaveEvent);
        btnPickImage = findViewById(R.id.btnPickImage);

        btnClose = findViewById(R.id.btnCloseAdd);
        imgPreviewEvent = findViewById(R.id.imgPreviewEvent);
    }

    private void setupStatusSpinner() {
        String[] statusOptions = {"Active", "Inactive"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, statusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);
    }

    private void setupPriceFormatter() {

        etPrice.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

                if (isFormattingPrice) return;

                isFormattingPrice = true;

                String clean =
                        s.toString().replaceAll("[^\\d]", "");

                if (!clean.isEmpty()) {

                    try {

                        long parsed =
                                Long.parseLong(clean);

                        Locale localeID =
                                new Locale("id", "ID");

                        NumberFormat formatter =
                                NumberFormat.getInstance(localeID);

                        String formatted =
                                formatter.format(parsed);

                        etPrice.setText(formatted);
                        etPrice.setSelection(formatted.length());

                    } catch (Exception e) {
                        Log.e(TAG, "Format harga gagal", e);
                    }
                }

                isFormattingPrice = false;
            }
        });
    }

    private void formatExistingPrice(String price) {

        try {

            String clean = price.replaceAll("[^\\d]", "");

            if (!clean.isEmpty()) {

                long parsed = Long.parseLong(clean);

                Locale localeID = new Locale("id", "ID");

                NumberFormat formatter =
                        NumberFormat.getInstance(localeID);

                etPrice.setText(formatter.format(parsed));
            }

        } catch (Exception e) {
            etPrice.setText(price);
        }
    }

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog =
                new DatePickerDialog(
                        this,
                        (view, selectedYear, selectedMonth, selectedDay) -> {

                            String date =
                                    String.format(
                                            Locale.getDefault(),
                                            "%04d-%02d-%02d",
                                            selectedYear,
                                            selectedMonth + 1,
                                            selectedDay
                                    );

                            etDate.setText(date);
                        },
                        year,
                        month,
                        day
                );

        dialog.show();
    }

    private void handleSelectedImage(Uri uri) {

        try {

            String mimeType =
                    getContentResolver().getType(uri);

            String ext = "jpg";

            if (mimeType != null) {

                String tempExt =
                        MimeTypeMap.getSingleton()
                                .getExtensionFromMimeType(mimeType);

                if (tempExt != null && !tempExt.isEmpty()) {
                    ext = tempExt;
                }
            }

            selectedImageName =
                    "event_" + System.currentTimeMillis() + "." + ext;

            etImg.setText(selectedImageName);

            selectedImageBase64 =
                    encodeImageToBase64(uri);

            Glide.with(this)
                    .load(uri)
                    .placeholder(R.drawable.bg_siksakubur)
                    .error(R.drawable.bg_siksakubur)
                    .into(imgPreviewEvent);

        } catch (Exception e) {

            Log.e(TAG, "Error membaca gambar", e);

            Toast.makeText(
                    this,
                    "Gagal membaca gambar",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private String encodeImageToBase64(Uri uri) throws Exception {

        InputStream inputStream =
                getContentResolver().openInputStream(uri);

        if (inputStream == null) {
            return "";
        }

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];

        int length;

        while ((length = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, length);
        }

        inputStream.close();

        byte[] bytes = outputStream.toByteArray();

        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private void loadPreviewFromImageName(String imageName) {

        if (imageName == null || imageName.trim().isEmpty()) {
            return;
        }

        String imageUrl = URL_UPLOADS + imageName;

        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.bg_siksakubur)
                .error(R.drawable.bg_siksakubur)
                .into(imgPreviewEvent);
    }

    private boolean validateInput() {

        if (etTitle.getText().toString().trim().isEmpty()
                || etArtist.getText().toString().trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Judul dan artis wajib diisi",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (etPrice.getText().toString().trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Harga wajib diisi",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (etDate.getText().toString().trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Tanggal wajib diisi",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (etStock.getText().toString().trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Stok tiket wajib diisi",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        return true;
    }

    private void saveToDatabase() {

        StringRequest request =
                new StringRequest(
                        Request.Method.POST,
                        URL_MANAGE,

                        response -> {

                            Log.d(TAG, "SERVER RESPONSE: " + response);

                            if (response.trim().contains("success")) {

                                String message;

                                if (isEditMode) {
                                    message = "Event berhasil diupdate";
                                } else {
                                    message = "Event berhasil ditambahkan";
                                }

                                Toast.makeText(
                                        this,
                                        message,
                                        Toast.LENGTH_SHORT
                                ).show();

                                finish();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Response: " + response,
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        },

                        error -> {

                            Log.e(TAG, "VOLLEY ERROR", error);

                            Toast.makeText(
                                    this,
                                    "Gagal koneksi ke server",
                                    Toast.LENGTH_LONG
                                ).show();
                        }
                ) {

                    @Override
                    protected Map<String, String> getParams() {

                        Map<String, String> params =
                                new HashMap<>();

                        String cleanPrice =
                                etPrice.getText()
                                        .toString()
                                        .replaceAll("[^0-9]", "");

                        String cleanStock =
                                etStock.getText()
                                        .toString()
                                        .replaceAll("[^0-9]", "");
                        
                        String status = spStatus.getSelectedItem().toString().toLowerCase();

                        params.put(
                                "operation",
                                isEditMode ? "update" : "insert"
                        );

                        params.put("id", eventId);

                        params.put("title",
                                etTitle.getText().toString().trim());

                        params.put("artist",
                                etArtist.getText().toString().trim());

                        params.put("price", cleanPrice);

                        params.put("date",
                                etDate.getText().toString().trim());

                        params.put("time",
                                etTime.getText().toString().trim());

                        params.put("location",
                                etLocation.getText().toString().trim());

                        params.put("category",
                                etCategory.getText().toString().trim());

                        params.put("description",
                                etDesc.getText().toString().trim());

                        params.put("image_name",
                                etImg.getText().toString().trim());

                        params.put("stock", cleanStock);
                        params.put("status", status);

                        if (!selectedImageBase64.isEmpty()) {

                            params.put(
                                    "image_data",
                                    selectedImageBase64
                            );
                        }

                        return params;
                    }
                };

        request.setRetryPolicy(
                new DefaultRetryPolicy(
                        30000,
                        2,
                        DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
                )
        );

        Volley.newRequestQueue(this).add(request);
    }
}