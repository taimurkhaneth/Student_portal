package com.szabist.studentcard;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

/**
 * Optional Google Maps integration with campus location markers, search, and external navigation.
 */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private TextView tvMarkerTitle, tvCoords;
    private EditText etSearch;

    private String selectedTitle = "SZABIST Islamabad Campus";
    private double selectedLat = 33.6844;
    private double selectedLng = 73.0479;
    private String selectedAddress = "Sector H-8/4, Islamabad";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        Toolbar toolbar = findViewById(R.id.toolbarMap);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        tvMarkerTitle = findViewById(R.id.tvMapMarkerTitle);
        tvCoords = findViewById(R.id.tvMapCoords);
        etSearch = findViewById(R.id.etMapSearch);
        LinearLayout fallbackCard = findViewById(R.id.mapFallbackCard);

        if (hasMapsApiKey()) {
            fallbackCard.setVisibility(View.GONE);
            SupportMapFragment mapFragment = SupportMapFragment.newInstance();
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.mapContainer, mapFragment)
                    .commit();
            mapFragment.getMapAsync(this);
        }

        findViewById(R.id.btnOpenExternalMap).setOnClickListener(v -> openExternalMaps());
        findViewById(R.id.btnMapSearch).setOnClickListener(v -> performSearch());

        Button btnMain = findViewById(R.id.btnLocMain);
        Button btnLibrary = findViewById(R.id.btnLocLibrary);
        Button btnAiLab = findViewById(R.id.btnLocAiLab);

        btnMain.setOnClickListener(v -> selectLocation("SZABIST Main Campus", 33.6844, 73.0479, "Sector H-8/4, Islamabad"));
        btnLibrary.setOnClickListener(v -> selectLocation("Block A - Central Library", 33.6848, 73.0483, "Block A, Ground Floor"));
        btnAiLab.setOnClickListener(v -> selectLocation("Block B - AI & Robotics Lab", 33.6841, 73.0474, "Block B, 2nd Floor"));
    }

    private boolean hasMapsApiKey() {
        try {
            ApplicationInfo ai = getPackageManager().getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA);
            if (ai.metaData != null) {
                String key = ai.metaData.getString("com.google.android.geo.API_KEY", "");
                return key != null && !key.trim().isEmpty();
            }
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return false;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;
        updateMapMarker();
    }

    private void selectLocation(String title, double lat, double lng, String address) {
        selectedTitle = title;
        selectedLat = lat;
        selectedLng = lng;
        selectedAddress = address;

        tvMarkerTitle.setText(title);
        tvCoords.setText(lat + "° N, " + lng + "° E • " + address);
        updateMapMarker();
        Toast.makeText(this, "Selected: " + title, Toast.LENGTH_SHORT).show();
    }

    private void updateMapMarker() {
        if (googleMap == null) return;
        LatLng pos = new LatLng(selectedLat, selectedLng);
        googleMap.clear();
        googleMap.addMarker(new MarkerOptions().position(pos).title(selectedTitle).snippet(selectedAddress));
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 16f));
    }

    private void performSearch() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        if (query.contains("library") || query.contains("block a")) {
            selectLocation("Block A - Central Library", 33.6848, 73.0483, "Block A, Ground Floor");
        } else if (query.contains("ai") || query.contains("lab") || query.contains("block b")) {
            selectLocation("Block B - AI & Robotics Lab", 33.6841, 73.0474, "Block B, 2nd Floor");
        } else {
            selectLocation("SZABIST Main Campus", 33.6844, 73.0479, "Sector H-8/4, Islamabad");
        }
    }

    private void openExternalMaps() {
        Uri geoUri = Uri.parse("geo:" + selectedLat + "," + selectedLng + "?q=" + Uri.encode(selectedTitle + " Islamabad"));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        startActivity(Intent.createChooser(mapIntent, "Open Location"));
    }
}
