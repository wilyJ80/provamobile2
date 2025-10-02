package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class MainActivity2 extends AppCompatActivity {

    private static final int REQUEST_LOCATION_UPDATES = 1;
    private FusedLocationProviderClient cl;
    private LocationRequest req;
    private LocationCallback cb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        Button btnStart = (Button) findViewById(R.id.btn1);
        Button btnStop = (Button) findViewById(R.id.btn2);

        btnStart.setOnClickListener(v -> {
            startLocationUpdate();
        });

        btnStop.setOnClickListener(v -> {
            stopLocationUpdate();
        });
    }

    public void startLocationUpdate(){
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            cl = LocationServices.getFusedLocationProviderClient(this);

            long timeInterval=5*1000;
            req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, timeInterval).build();

            cb = new LocationCallback() {
                @Override
                public void onLocationResult(@NonNull LocationResult locationResult) {
                    super.onLocationResult(locationResult);

                    Location location = locationResult.getLastLocation();
                    updateLocationTextView(location);
                }
            };

            cl.requestLocationUpdates(req, cb, null);

        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_UPDATES);
        }
    }

    public void updateLocationTextView(Location location) {
        TextView text = (TextView) findViewById(R.id.text);
        String s = "Last location data:\n";
        if (location != null) {
            s+="Latitude: " + location.getLatitude() + "\n";
            s+="Longitude: " + location.getLongitude() + "\n";
            s+="Altitude: " + location.getAltitude() + "\n";
            s+="Bearing (rads): " + location.getBearing() + "\n";
            s+="Speed (m/s): " + location.getSpeed() + "\n";
            s+= "Precision (m): " + location.getAccuracy() + "\n";
        }
        text.setText(s);
    }
    public void stopLocationUpdate(){
        if (cl != null) {
            cl.removeLocationUpdates(cb);
            updateLocationTextView(null);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_LOCATION_UPDATES) {
            if (grantResults.length == 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdate();
            } else {
                Toast.makeText(this, "No permissions", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }
}