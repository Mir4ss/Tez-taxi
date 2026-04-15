package com.example.teztaxi;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnNextOrGetStarted;
    private TextView tvSkip, tvIndicators;
    private OnboardingAdapter adapter;

    // 1. Бұл жерге өз суреттеріңіздің атын жазасыз (drawable папкасындағы)
    // Қазірше ic_launcher қоя тұрдым, кейін өзгертесіз
    private int[] images = {
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher
    };

    // 2. Слайдтардың тақырыптары
    private String[] titles = {
            "Fast Taxi Booking",
            "The Editorial Transit",
            "Safe & Seamless"
    };

    // 3. Слайдтардың сипаттамасы
    private String[] descriptions = {
            "Your City, Curated. Experience transit that matches your pace.",
            "URBAN MOBILITY CURATED. Initializing journey.",
            "Elevated Standards. Secure payments and a dedicated rating system."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        btnNextOrGetStarted = findViewById(R.id.btnNextOrGetStarted);
        tvSkip = findViewById(R.id.tvSkip);
        tvIndicators = findViewById(R.id.tvIndicators);

        // Адаптерді қосу
        adapter = new OnboardingAdapter(images, titles, descriptions);
        viewPager.setAdapter(adapter);

        // Слайд ауысқан кезде нөмірін және батырманы өзгерту
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                // 1/3, 2/3, 3/3 деп көрсетіп тұру
                tvIndicators.setText((position + 1) + " / " + titles.length);

                // Егер ең соңғы бет болса "Get Started" деп өзгертеміз
                if (position == titles.length - 1) {
                    btnNextOrGetStarted.setText("Get Started");
                } else {
                    btnNextOrGetStarted.setText("Next  →");
                }
            }
        });

        // Skip батырмасы
        tvSkip.setOnClickListener(v -> finishOnboarding());

        // Next / Get Started батырмасы
        btnNextOrGetStarted.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() + 1 < adapter.getItemCount()) {
                // Келесі бетке өту
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1);
            } else {
                // Соңғы бет болса, аяқтау
                finishOnboarding();
            }
        });
    }

    private void finishOnboarding() {
        // Екінші рет кіргенде қайта шықпауы үшін жадыға сақтаймыз
        SharedPreferences prefs = getSharedPreferences("RideAppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("isFirstTime", false);
        editor.apply();

        // Логин бетіне өту
        startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
        finish();
    }
}