package com.example.aplikasieventkonser;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPass, etAddress;
    private MaterialButton btnSave, btnChoosePhoto;
    private ImageView btnBackEdit, imgProfilePreview;

    private String oldEmail;
    private String selectedPhotoName = "";
    private String selectedPhotoBase64 = "";

    private static final String URL_UPDATE = Config.URL_UPDATE_PROFILE;
    private static final String URL_PHOTO = Config.URL_UPLOADS_PROFILES;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    handleSelectedImage(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_edit_profile);

        etName = findViewById(R.id.etEditName);
        etEmail = findViewById(R.id.etEditEmail);
        etPass = findViewById(R.id.etEditPassword);
        etAddress = findViewById(R.id.etEditAddress);
        btnSave = findViewById(R.id.btnSaveProfile);
        btnBackEdit = findViewById(R.id.btnBackEdit);
        btnChoosePhoto = findViewById(R.id.btnChoosePhoto);
        imgProfilePreview = findViewById(R.id.imgProfilePreview);

        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);

        String currentName = pref.getString("userName", "");
        String currentEmail = pref.getString("userEmail", "");
        String currentAddress = pref.getString("userAddress", "");
        String currentPhoto = pref.getString("userPhoto", "");

        oldEmail = currentEmail;

        etName.setText(currentName);
        etEmail.setText(currentEmail);
        etAddress.setText(currentAddress);
        etPass.setText("");

        loadCurrentPhoto(currentPhoto);

        btnBackEdit.setOnClickListener(v -> finish());

        btnChoosePhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String addr = etAddress.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Nama dan Email wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            updateToDatabase(name, email, pass, addr, pref);
        });
    }

    private void loadCurrentPhoto(String photoName) {
        if (photoName == null || photoName.trim().isEmpty()) {
            imgProfilePreview.setImageDrawable(null);
            return;
        }

        Glide.with(this)
                .load(URL_PHOTO + photoName)
                .placeholder(android.R.color.transparent)
                .error(android.R.color.transparent)
                .into(imgProfilePreview);
    }

    private void handleSelectedImage(Uri uri) {
        try {
            selectedPhotoName = "profile_" + System.currentTimeMillis() + ".jpg";
            selectedPhotoBase64 = imageToJpegBase64(uri);

            Glide.with(this)
                    .load(uri)
                    .into(imgProfilePreview);

        } catch (Exception e) {
            Toast.makeText(this, "Gagal membaca foto", Toast.LENGTH_SHORT).show();
        }
    }

    private String imageToJpegBase64(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        if (inputStream == null) return "";

        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
        inputStream.close();

        if (bitmap == null) return "";

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, byteArrayOutputStream);

        byte[] bytes = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private void updateToDatabase(String name, String email, String pass, String addr, SharedPreferences pref) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_UPDATE,
                response -> {
                    if (response.trim().equals("success")) {
                        SharedPreferences.Editor editor = pref.edit();
                        editor.putString("userName", name);
                        editor.putString("userEmail", email);
                        editor.putString("userAddress", addr);

                        if (!selectedPhotoName.isEmpty()) {
                            editor.putString("userPhoto", selectedPhotoName);
                        }

                        editor.apply();

                        Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Server: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal konek ke laptop! Cek IP", Toast.LENGTH_SHORT).show()) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("old_email", oldEmail);
                p.put("fullname", name);
                p.put("email", email);
                p.put("password", pass);
                p.put("address", addr);

                if (!selectedPhotoBase64.isEmpty()) {
                    p.put("photo_name", selectedPhotoName);
                    p.put("photo_data", selectedPhotoBase64);
                }

                return p;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
