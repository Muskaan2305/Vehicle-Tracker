package com.example.bustrackingpassenger;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DriverDashboardActivity extends FragmentActivity implements OnMapReadyCallback {

    private TextView routeInfo, nextStopInfo;
    private Button logoutBtn;

    private GoogleMap mMap;
    private Marker busMarker;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    private FirebaseFirestore db;
    private DocumentReference liveRef;

    private static final float BUS_ZOOM = 16f;

    private String tripID;
    private String routeName;

    private final List<LatLng> routeA = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);

        routeInfo = findViewById(R.id.routeInfo);
        nextStopInfo = findViewById(R.id.nextStopInfo);
        logoutBtn = findViewById(R.id.logoutBtn);

        routeName = getIntent().getStringExtra("route");
        tripID = getIntent().getStringExtra("tripID");

        if (routeName == null) routeName = "Unknown Route";
        if (tripID == null) tripID = "bus1";

        routeInfo.setText("Route: " + routeName);
        nextStopInfo.setText("NEXT STOP:");

        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        liveRef = db.collection("livetracking").document(tripID);

        logoutBtn.setOnClickListener(v -> {
            SharedPreferences.Editor editor =
                    getSharedPreferences("DriverPrefs", MODE_PRIVATE).edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(this, ActivityRoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        loadRouteA();
        drawRoutePath();

        LatLng start = routeA.get(0);

        busMarker = mMap.addMarker(
                new MarkerOptions()
                        .position(start)
                        .title("Live Bus")
        );

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(start, BUS_ZOOM));

        startLiveGpsUpdates();
    }

    private void loadRouteA() {
        routeA.add(new LatLng(26.399329, 75.880921));
        routeA.add(new LatLng(26.399743, 75.879796));
        routeA.add(new LatLng(26.400664, 75.877677));
        routeA.add(new LatLng(26.401327, 75.876116));
        routeA.add(new LatLng(26.403585, 75.870822));
        routeA.add(new LatLng(26.407421, 75.861169));
    }

    private void drawRoutePath() {
        if (mMap == null || routeA.isEmpty()) return;

        PolylineOptions polylineOptions = new PolylineOptions()
                .addAll(routeA)
                .color(0xFF1565C0)
                .width(10f)
                .geodesic(true);

        mMap.addPolyline(polylineOptions);
    }

    private void updateBusMarker(LatLng latLng) {
        if (mMap == null) return;

        if (busMarker == null) {
            busMarker = mMap.addMarker(
                    new MarkerOptions()
                            .position(latLng)
                            .title("Live Bus")
            );
        } else {
            busMarker.setPosition(latLng);
        }

        mMap.animateCamera(
                CameraUpdateFactory.newLatLngZoom(latLng, BUS_ZOOM)
        );
    }

    private void sendLocationToFirebase(LatLng latLng) {
        if (liveRef == null) return;

        HashMap<String, Object> data = new HashMap<>();
        data.put("lat", latLng.latitude);
        data.put("lng", latLng.longitude);
        data.put("lastUpdated", System.currentTimeMillis());
        data.put("routeName", routeName);

        liveRef.set(data, SetOptions.merge());
    }

    private void startLiveGpsUpdates() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    101
            );
            return;
        }

        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                4000
        )
                .setMinUpdateIntervalMillis(2000)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                android.location.Location location =
                        locationResult.getLastLocation();

                if (location == null) return;

                LatLng realPosition = new LatLng(
                        location.getLatitude(),
                        location.getLongitude()
                );

                updateBusMarker(realPosition);
                sendLocationToFirebase(realPosition);
            }
        };

        fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }
}