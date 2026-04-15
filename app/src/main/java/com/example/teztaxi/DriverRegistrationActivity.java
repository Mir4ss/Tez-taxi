package com.example.teztaxi;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class DriverRegistrationActivity extends AppCompatActivity {

    private EditText etDriverName, etDriverPhone, etBrand, etModel, etPlate;
    private Button btnSubmitDriver;
    private ImageView btnBack;

    // Жаңа қосылған элементтер
    private RelativeLayout btnChooseFile;
    private ImageView ivDriverLicense;
    private LinearLayout layoutUploadPlaceholder;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Суреттің сілтемесін (URI) сақтайтын айнымалы
    private Uri imageUri = null;

    // Галереяны ашатын заманауи құрал
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    // Сурет таңдалған кезде:
                    imageUri = result.getData().getData();

                    // placeholder (текст пен кішкентай иконканы) жасырып тастаймыз
                    layoutUploadPlaceholder.setVisibility(View.GONE);

                    // Таңдалған суретті үлкен етіп көрсетеміз
                    ivDriverLicense.setVisibility(View.VISIBLE);
                    ivDriverLicense.setImageURI(imageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_registration);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setListeners();
    }

    private void initViews() {
        etDriverName = findViewById(R.id.etDriverName);
        etDriverPhone = findViewById(R.id.etDriverPhone);
        etBrand = findViewById(R.id.etBrand);
        etModel = findViewById(R.id.etModel);
        etPlate = findViewById(R.id.etPlate);
        btnSubmitDriver = findViewById(R.id.btnSubmitDriver);
        btnBack = findViewById(R.id.btnBack);

        // Жаңа элементтерді табу
        btnChooseFile = findViewById(R.id.btnChooseFile);
        ivDriverLicense = findViewById(R.id.ivDriverLicense);
        layoutUploadPlaceholder = findViewById(R.id.layoutUploadPlaceholder);
    }

    private void setListeners() {
        btnBack.setOnClickListener(v -> finish());

        // Сурет таңдау батырмасын (бүкіл квадратты) басқанда галерея ашылады
        btnChooseFile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            galleryLauncher.launch(intent);
        });

        btnSubmitDriver.setOnClickListener(v -> {
            if (validateInputs()) {
                saveDriverDataToFirestore();
            }
        });
    }

    private boolean validateInputs() {
        if (etDriverName.getText().toString().isEmpty() ||
                etDriverPhone.getText().toString().isEmpty() ||
                etBrand.getText().toString().isEmpty() ||
                etModel.getText().toString().isEmpty() ||
                etPlate.getText().toString().isEmpty()) {

            Toast.makeText(this, "Барлық өрістерді толтырыңыз!", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Сурет таңдалған ба, жоқ па тексеру
        if (imageUri == null) {
            Toast.makeText(this, "Жүргізуші куәлігінің суретін жүктеңіз!", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void saveDriverDataToFirestore() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Қате: Пайдаланушы табылмады.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmitDriver.setEnabled(false);
        btnSubmitDriver.setText("Жүктелуде...");

        String uid = user.getUid();

        Map<String, Object> driverData = new HashMap<>();
        driverData.put("name", etDriverName.getText().toString().trim());
        driverData.put("phone", etDriverPhone.getText().toString().trim());
        driverData.put("vehicleBrand", etBrand.getText().toString().trim());
        driverData.put("vehicleModel", etModel.getText().toString().trim());
        driverData.put("vehiclePlate", etPlate.getText().toString().trim().toUpperCase());

        driverData.put("role", "Driver");
        driverData.put("email", user.getEmail());
        driverData.put("verificationStatus", "Pending");

        // ЕСКЕРТУ: Қазір біз суреттің өзін бұлтқа (Firebase Storage) сақтап жатқан жоқпыз.
        // Бұл тек базаға жазу коды. Суретті Firebase Storage-ке сақтау логикасын
        // егер сіз дайын болсаңыз келесі қадамда қосамыз.

        driverData.put("createdAt", System.currentTimeMillis());

        db.collection("users").document(uid)
                .set(driverData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Өтінім қабылданды! Тексеруді күтіңіз.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(DriverRegistrationActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Қате: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSubmitDriver.setEnabled(true);
                    btnSubmitDriver.setText("Submit Application  →");
                });
    }
}