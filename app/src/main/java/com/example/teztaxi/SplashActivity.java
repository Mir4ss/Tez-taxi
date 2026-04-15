package com.example.teztaxi;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash); // Бұл жерде сіздің 2-суреттегі дизайныңыз болады

        // 2 секунд (2000 мс) күтіп, сосын тексеру жасаймыз
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            checkUserStatus();
        }, 2000);
    }

    private void checkUserStatus() {
        SharedPreferences prefs = getSharedPreferences("RideAppPrefs", MODE_PRIVATE);
        boolean isFirstTime = prefs.getBoolean("isFirstTime", true);

        if (isFirstTime) {
            // Егер бірінші рет болса -> Таныстыру бетіне жібереміз
            startActivity(new Intent(SplashActivity.this, OnboardingActivity.class));
            finish();
        } else {
            // Егер таныстырудан өткен болса, аккаунтты тексереміз
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

            if (currentUser != null && currentUser.isEmailVerified()) {
                // АДАМ КІРІП ТҰР! Бірақ оның РӨЛІ бар ма? Соны Firestore-дан тексереміз!
                FirebaseFirestore.getInstance().collection("users")
                        .document(currentUser.getUid())
                        .get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists() && documentSnapshot.contains("role")) {
                                String role = documentSnapshot.getString("role");
                                // Егер рөлі нақты таңдалған болса (Client, Driver, Admin) ғана MainActivity-ге жібереміз
                                if (role != null && (role.equals("Client") || role.equals("Driver") || role.equals("Admin"))) {
                                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                                } else {
                                    // Рөлі жоқ немесе қате болса, күштеп таңдау бетіне жібереміз
                                    startActivity(new Intent(SplashActivity.this, RoleSelectionActivity.class));
                                }
                            } else {
                                // Firestore-да құжат мүлдем жоқ болса
                                startActivity(new Intent(SplashActivity.this, RoleSelectionActivity.class));
                            }
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            // Интернет немесе база қатесі болса, логинге қайтарамыз
                            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                            finish();
                        });
            } else {
                // Аккаунтқа кірмеген -> Логин бетіне
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish();
            }
        }
    }
}