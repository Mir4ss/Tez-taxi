package com.example.teztaxi;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // МІНЕ СЫРЫ: Енді Hello World (activity_main) емес, Карта дизайнын ашады
        setContentView(R.layout.activity_client_map);

        // Картаны тауып, іске қосу
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Төменгі навигацияны (Bottom Nav) баптау
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            // Бұл жерге кейін Activity және Profile беттеріне өтуді қосамыз
            return true;
        });
    }

    // Карта дайын болғанда жұмыс істейтін функция
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Картаның стилін осында өзгертеміз (қара-көк дизайнды кейін қосамыз)
        // Әзірге камераны Қазақстанға (мысалы, Астанаға) апарып қояйық
        LatLng astana = new LatLng(51.169392, 71.449074);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(astana, 12f));
    }
}