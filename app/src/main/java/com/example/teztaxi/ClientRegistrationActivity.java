package com.example.teztaxi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class ClientRegistrationActivity extends AppCompatActivity {

    private EditText etName, etPhone, etDob;
    private Button btnCreateClient;
    private ImageView btnBack;
    private CheckBox cbTerms;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_registration);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initViews();
        setListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etDob = findViewById(R.id.etDob);
        btnCreateClient = findViewById(R.id.btnCreateClient);
        btnBack = findViewById(R.id.btnBack);
        cbTerms = findViewById(R.id.cbTerms);
    }

    private void setListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnCreateClient.setOnClickListener(v -> {
            if (validateInputs()) {
                saveClientDataToFirestore();
            }
        });
    }

    private boolean validateInputs() {
        if (etName.getText().toString().isEmpty() ||
                etPhone.getText().toString().isEmpty() ||
                etDob.getText().toString().isEmpty()) {
            showToast("Барлық өрістерді толтырыңыз!");
            return false;
        }

        if (!cbTerms.isChecked()) {
            showToast("Ережелермен келісуіңіз керек!");
            return false;
        }

        return true;
    }

    private void saveClientDataToFirestore() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            showToast("Қате: Пайдаланушы жүйеден табылмады.");
            return;
        }

        btnCreateClient.setEnabled(false);
        btnCreateClient.setText("Сақталуда...");

        String uid = user.getUid();

        Map<String, Object> clientData = new HashMap<>();
        clientData.put("name", etName.getText().toString().trim());
        clientData.put("phone", etPhone.getText().toString().trim());
        clientData.put("dob", etDob.getText().toString().trim());
        clientData.put("role", "Client");
        clientData.put("email", user.getEmail()); // Базада көрініп тұруы үшін поштасын да қоса саламыз
        clientData.put("createdAt", System.currentTimeMillis());

        // SetOptions.merge() - бар мәліметті жоймай, жаңасын қосады
        db.collection("users").document(uid)
                .set(clientData, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    showToast("Профиль сәтті сақталды!");
                    Intent intent = new Intent(ClientRegistrationActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    showToast("Деректер сақталмады: " + e.getMessage());
                    btnCreateClient.setEnabled(true);
                    btnCreateClient.setText("Save Profile  →");
                });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}