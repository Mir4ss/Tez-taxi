package com.example.teztaxi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RoleSelectionActivity extends AppCompatActivity {

    private MaterialCardView cardClient, cardDriver, cardAdmin;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        cardClient = findViewById(R.id.cardClient);
        cardDriver = findViewById(R.id.cardDriver);
        cardAdmin = findViewById(R.id.cardAdmin);

        // Карточкаларды басқан кездегі әрекеттер
        cardClient.setOnClickListener(v -> {
            Intent intent = new Intent(RoleSelectionActivity.this, ClientRegistrationActivity.class);
            startActivity(intent);
        });

        cardDriver.setOnClickListener(v -> {
            // Бұл бетті келесі қадамда жасаймыз
            Intent intent = new Intent(RoleSelectionActivity.this, DriverRegistrationActivity.class);
            intent.putExtra("ROLE", "Driver");
            startActivity(intent);
        });

        cardAdmin.setOnClickListener(v -> {
            showToast("Админ тіркелуі әзірге жабық.");
        });
    }

    private void saveRoleAndProceed(String selectedRole) {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        // Базадағы "role" деген өрісті жаңарту
        Map<String, Object> updates = new HashMap<>();
        updates.put("role", selectedRole);

        db.collection("users").document(uid)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Рөл таңдалды: " + selectedRole, Toast.LENGTH_SHORT).show();
                    goToMainActivity();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Қате шықты: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void goToMainActivity() {
        Intent intent = new Intent(RoleSelectionActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Экранға қысқа хабарлама шығаратын көмекші функция
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}