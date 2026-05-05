package com.example.bustrackingpassenger;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DriverSecurityVerificationActivity extends AppCompatActivity {

    EditText securityKeyInput;
    Button verifyBtn;
    TextView routeTitle;

    String routeName;
    String routeId;

    // 🔐 Bus-specific key (later fetched from Firebase)
    final String BUS_KEY = "NAB2023";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_security_verification);

        routeTitle = findViewById(R.id.routeTitle);
        securityKeyInput = findViewById(R.id.securityKeyInput);
        verifyBtn = findViewById(R.id.verifyBtn);

        routeName = getIntent().getStringExtra("routeName");
        routeId = getIntent().getStringExtra("routeId");

        if (routeName == null) routeName = "Unknown Route";
        routeTitle.setText("Route: " + routeName);

        SharedPreferences prefs =
                getSharedPreferences("BusVerificationPrefs", MODE_PRIVATE);

        String today = new SimpleDateFormat("yyyyMMdd", Locale.getDefault())
                .format(new Date());

        verifyBtn.setOnClickListener(v -> {

            String enteredKey = securityKeyInput.getText().toString().trim();

            if (enteredKey.isEmpty()) {
                Toast.makeText(this, "Enter Bus Security Key", Toast.LENGTH_SHORT).show();
                return;
            }

            // ❌ Wrong bus key
            if (!enteredKey.equals(BUS_KEY)) {
                Toast.makeText(this, "Invalid Bus Key for this route", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Save verified bus & route
            prefs.edit()
                    .putString("verifiedRouteId", routeId)
                    .putString("verifiedRouteName", routeName)
                    .putString("verifiedDate", today)
                    .apply();

            Toast.makeText(this, "Bus Verified Successfully", Toast.LENGTH_SHORT).show();

            // 🚍 Proceed to dashboard
            Intent intent = new Intent(
                    DriverSecurityVerificationActivity.this,
                    DriverDashboardActivity.class
            );
            intent.putExtra("route", routeName);
            intent.putExtra("routeId", routeId);

            startActivity(intent);
            finish();
        });
    }
}