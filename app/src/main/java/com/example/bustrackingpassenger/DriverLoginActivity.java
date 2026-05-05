package com.example.bustrackingpassenger;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class DriverLoginActivity extends AppCompatActivity {

    EditText driverIdInput, passwordInput;
    Button loginBtn;

    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🚀 Auto-login check
        SharedPreferences prefs = getSharedPreferences("DriverPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, DriverRouteSelectionActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_driver_login);

        driverIdInput = findViewById(R.id.driverIdInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);

        db = FirebaseFirestore.getInstance();

        loginBtn.setOnClickListener(v -> {

            String id = driverIdInput.getText().toString().trim();
            String pass = passwordInput.getText().toString().trim();

            if (id.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter ID and Password", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔐 FIRESTORE DRIVER AUTH USING driverId FIELD
            db.collection("drivers")
                    .whereEqualTo("driverID", id)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(querySnapshot -> handleLoginResult(querySnapshot, pass, id))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        e.printStackTrace();
                    });

        });
    }

    private void handleLoginResult(QuerySnapshot querySnapshot, String pass, String enteredId) {

        if (querySnapshot.isEmpty()) {
            Toast.makeText(this, "Driver not found", Toast.LENGTH_SHORT).show();
            return;
        }

        DocumentSnapshot documentSnapshot = querySnapshot.getDocuments().get(0);

        String savedPassword = documentSnapshot.getString("password");

        if (savedPassword != null && savedPassword.equals(pass)) {

            SharedPreferences.Editor editor =
                    getSharedPreferences("DriverPrefs", MODE_PRIVATE).edit();

            editor.putBoolean("isLoggedIn", true);
            editor.putString("driverID", enteredId);
            editor.apply();

            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this, DriverRouteSelectionActivity.class));
            finish();

        } else {
            Toast.makeText(this, "Incorrect Password", Toast.LENGTH_SHORT).show();
        }
    }
}
