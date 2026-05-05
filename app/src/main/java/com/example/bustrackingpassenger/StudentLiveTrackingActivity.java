package com.example.bustrackingpassenger;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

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
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class StudentLiveTrackingActivity extends FragmentActivity
        implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker busMarker;
    private TextView routeInfo;

    private static final float BUS_CAMERA_ZOOM = 16f;

    private FirebaseFirestore db;
    private DocumentReference liveRef;
    private ListenerRegistration listenerRegistration;

    private final List<LatLng> routeA = new ArrayList<>();

    private String tripID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_live_tracking);

        routeInfo = findViewById(R.id.routeInfo);

        tripID = getIntent().getStringExtra("tripId");
        if (tripID == null) tripID = "bus1";

        routeInfo.setText("Live Bus Tracking");

        db = FirebaseFirestore.getInstance();
        liveRef = db.collection("livetracking").document(tripID);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        loadRouteA();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setMapToolbarEnabled(false);

        drawRoutePath();

        LatLng start = routeA.get(0);

        busMarker = mMap.addMarker(
                new MarkerOptions()
                        .position(start)
                        .title("Live Bus")
        );

        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(start, BUS_CAMERA_ZOOM)
        );

        startListeningToBusLocation();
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

    private void startListeningToBusLocation() {
        listenerRegistration = liveRef.addSnapshotListener((snapshot, error) -> {
            if (error != null || snapshot == null || !snapshot.exists()) return;

            Double lat = snapshot.getDouble("lat");
            Double lng = snapshot.getDouble("lng");

            if (lat == null || lng == null) return;

            LatLng busPosition = new LatLng(lat, lng);
            updateBusMarker(busPosition);
        });
    }

    private void updateBusMarker(LatLng position) {
        if (mMap == null) return;

        if (busMarker == null) {
            busMarker = mMap.addMarker(
                    new MarkerOptions()
                            .position(position)
                            .title("Live Bus")
            );
        } else {
            busMarker.setPosition(position);
        }

        mMap.animateCamera(
                CameraUpdateFactory.newLatLngZoom(position, BUS_CAMERA_ZOOM)
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}