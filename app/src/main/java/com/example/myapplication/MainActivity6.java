package com.example.myapplication;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity6 extends AppCompatActivity {
    private static final int PERMISSION_REQUEST_LOCATION = 1;
    private static final String PREFS_NAME = "GnssFilterPrefs";
    private static final String KEY_FIX_TOGGLE = "fixToggleState";
    private static final String KEY_CONSTELLATION_FILTER = "constellationFilterId";

    private LocationManager locationManager;
    private GnssStatus.Callback gnssCallback;
    private GnssMapView gnssView;
    private TextView satellitesInViewTv;
    private TextView satellitesInFixTv;
    private Switch fixToggle;
    private RadioGroup constellationFilter;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main6);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        gnssView = findViewById(R.id.GNSSViewid);
        satellitesInViewTv = findViewById(R.id.satellites_in_view);
        satellitesInFixTv = findViewById(R.id.satellites_in_fix);
        fixToggle = findViewById(R.id.fix_toggle);
        constellationFilter = findViewById(R.id.constellation_filter);
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        loadPreferences();

        fixToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                gnssView.setFilterSatellites(isChecked);
                savePreferences(KEY_FIX_TOGGLE, isChecked);
            }
        });

        constellationFilter.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                updateConstellationFilter(checkedId);
                savePreferences(KEY_CONSTELLATION_FILTER, checkedId);
            }
        });

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_LOCATION);
        } else {
            startGnssUpdates();
        }
    }

    private void updateConstellationFilter(int checkedId) {
        if (checkedId == R.id.all_constellations) {
            gnssView.setConstellationFilter(0);
        } else if (checkedId == R.id.gps) {
            gnssView.setConstellationFilter(GnssStatus.CONSTELLATION_GPS);
        } else if (checkedId == R.id.glonass) {
            gnssView.setConstellationFilter(GnssStatus.CONSTELLATION_GLONASS);
        } else if (checkedId == R.id.beidou) {
            gnssView.setConstellationFilter(GnssStatus.CONSTELLATION_BEIDOU);
        } else if (checkedId == R.id.galileo) {
            gnssView.setConstellationFilter(GnssStatus.CONSTELLATION_GALILEO);
        }
    }

    private void loadPreferences() {
        boolean fixToggleState = sharedPreferences.getBoolean(KEY_FIX_TOGGLE, false);
        fixToggle.setChecked(fixToggleState);
        gnssView.setFilterSatellites(fixToggleState);

        int constellationFilterId = sharedPreferences.getInt(KEY_CONSTELLATION_FILTER, R.id.all_constellations);
        constellationFilter.check(constellationFilterId);
        updateConstellationFilter(constellationFilterId);
    }

    private void savePreferences(String key, boolean value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    private void savePreferences(String key, int value) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(key, value);
        editor.apply();
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startGnssUpdates();
            } else {
                Toast.makeText(this, "Location permission is required to see satellite data.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void startGnssUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, new android.location.LocationListener() {
            @Override
            public void onLocationChanged(@NonNull android.location.Location location) {

            }
        });
        gnssCallback = new GnssStatus.Callback() {
            @Override
            public void onSatelliteStatusChanged(@NonNull GnssStatus status) {
                super.onSatelliteStatusChanged(status);
                gnssView.newStatus(status);
                int satellitesInView = status.getSatelliteCount();
                int satellitesInFix = 0;
                for (int i = 0; i < satellitesInView; i++) {
                    if (status.usedInFix(i)) {
                        satellitesInFix++;
                    }
                }
                satellitesInViewTv.setText("Visible Satellites: " + satellitesInView);
                satellitesInFixTv.setText("Satellites in Fix: " + satellitesInFix);
            }
        };
        locationManager.registerGnssStatusCallback(gnssCallback, null);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (locationManager != null && gnssCallback != null) {
            locationManager.unregisterGnssStatusCallback(gnssCallback);
        }
    }
}
