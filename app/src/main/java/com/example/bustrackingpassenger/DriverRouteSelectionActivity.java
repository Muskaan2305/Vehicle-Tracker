package com.example.bustrackingpassenger;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class DriverRouteSelectionActivity extends AppCompatActivity {

    private Spinner routeSpinner;
    private Button continueBtn;

    // UI visible route names
    private static final String[] ROUTE_NAMES = {
            "New Market to Old Market",
            "Department to Hostel",
            "Campus to Niwai Station"
    };

    // Backend-safe route IDs
    private static final String[] ROUTE_IDS = {
            "ROUTE_01",
            "ROUTE_02",
            "ROUTE_03"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_route_selection);

        routeSpinner = findViewById(R.id.routeSpinner);
        continueBtn = findViewById(R.id.continueBtn);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, ROUTE_NAMES);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        routeSpinner.setAdapter(adapter);

        continueBtn.setOnClickListener(v -> {

            int selectedIndex = routeSpinner.getSelectedItemPosition();

            if (selectedIndex < 0 || selectedIndex >= ROUTE_NAMES.length) {
                return; // safety
            }

            String selectedRouteName = ROUTE_NAMES[selectedIndex];
            String selectedRouteId = ROUTE_IDS[selectedIndex];

            Intent intent = new Intent(
                    DriverRouteSelectionActivity.this,
                    DriverSecurityVerificationActivity.class
            );

            // ✅ Pass data to next screen
            intent.putExtra("routeName", selectedRouteName);
            intent.putExtra("routeId", selectedRouteId);

            startActivity(intent);
        });
    }
}
