package com.example.myapplication;

import android.content.Context;
import android.location.GnssStatus;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity6 extends AppCompatActivity {
    private static final int REQUEST_LOCATION_UPDATES=1;
    private LocationManager locationManager;
    GnssStatus.Callback gnssCallback;
    MainActivity5 gnssView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main6);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        gnssView = findViewById(R.id.GNSSViewid);

        // startGnssUpdate();
    }
}