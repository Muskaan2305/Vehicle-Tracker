package com.example.bustrackingpassenger;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class StudentRouteListActivity extends AppCompatActivity {

    Spinner studentRouteSpinner;
    Button continueStudentBtn;

    FirebaseFirestore db;

    String[] routes = {
            "New Market to Old Market",
            "Department to Hostel",
            "Campus to Niwai Station"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_route_list);

        studentRouteSpinner = findViewById(R.id.studentRouteSpinner);
        continueStudentBtn = findViewById(R.id.continueStudentBtn);

        db = FirebaseFirestore.getInstance();

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, routes);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        studentRouteSpinner.setAdapter(adapter);

        continueStudentBtn.setOnClickListener(v -> {
            String selectedRouteName = studentRouteSpinner.getSelectedItem().toString();
            fetchTripAndOpenMap(selectedRouteName);
        });
    }

    private void fetchTripAndOpenMap(String selectedRouteName) {

        // STEP 1: Find route using routeName
        db.collection("routes")
                .whereEqualTo("routeName", selectedRouteName)
                .limit(1)
                .get()
                .addOnSuccessListener(routeSnap -> {

                    if (routeSnap.isEmpty()) {
                        Toast.makeText(this, "Route not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String routeID = routeSnap.getDocuments().get(0).getString("routeID");

                    if (routeID == null) {
                        Toast.makeText(this, "Invalid route data", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // STEP 2: Find ACTIVE trip for this route
                    db.collection("trips")
                            .whereEqualTo("routeID", routeID)
                            .whereEqualTo("status", "ONGOING")
                            .limit(1)
                            .get()
                            .addOnSuccessListener(tripSnap -> {

                                if (tripSnap.isEmpty()) {
                                    Toast.makeText(this,
                                            "No active bus for this route",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                String tripID = tripSnap.getDocuments().get(0).getId();

                                // STEP 3: Open live map
                                Intent intent =
                                        new Intent(this, StudentLiveTrackingActivity.class);
                                intent.putExtra("tripID", tripID);
                                intent.putExtra("routeName", selectedRouteName); // ✅ FIX
                                startActivity(intent);
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Trip error: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Route error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show()
                );
    }
}