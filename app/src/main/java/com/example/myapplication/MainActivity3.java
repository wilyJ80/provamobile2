package com.example.myapplication;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity3 extends AppCompatActivity {

    private static final int REQUEST_LOCATION_UPDATES = 1;
    private LocationManager manager;
    private TextView text;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

        text= (TextView) findViewById(R.id.text);
        manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        startGnssStatus();
    }

    public void startGnssStatus(){
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            manager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000,
                    0,
                    new android.location.LocationListener() {
                        @Override
                        public void onLocationChanged(@NonNull android.location.Location location) {

                        }
                    }
            );
            GnssStatus.Callback cb = new GnssStatus.Callback() {
                @Override
                public void onSatelliteStatusChanged(@NonNull GnssStatus status) {
                    super.onSatelliteStatusChanged(status);
                    updateGnssTextView(status);
                }
            };
            manager.registerGnssStatusCallback(cb, new Handler(Looper.getMainLooper()));

        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_UPDATES);
        }
    }

    /*
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_LOCATION_UPDATES) {
            if (grantResults.length == 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startGnssStatus();

            }
        }
    }
     */

    private void updateGnssTextView (GnssStatus status) {
        StringBuilder sb = new StringBuilder();
        int count = status.getSatelliteCount();
        sb.append("Visible satellites: ").append(count).append("\n");
        for (int i = 0; i < count; i++) {
            int svid = status.getSvid(i);
            float azimuth = status.getAzimuthDegrees(i);
            float elevation = status.getElevationDegrees(i);
            boolean used = status.usedInFix(i);
            sb.append("SVID: ").append(svid).append(" | Azimuth: ").append(azimuth).append("* | Elevation: ").append(elevation).append("* | Used on fix: ").append(used).append("\n");
        }
        text.setText(sb.toString());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_LOCATION_UPDATES) {
            if (grantResults.length == 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startGnssStatus();

            } else {
                Toast.makeText(this, "No permissions for GNSS data", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }
}