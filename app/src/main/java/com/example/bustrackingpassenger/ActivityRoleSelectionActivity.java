package com.example.bustrackingpassenger;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.widget.Button;
public class ActivityRoleSelectionActivity extends AppCompatActivity {

    @Override
    protected void  onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_role_selection);

        // 🔹 Remove this line if you don't have a View with id="main"
        // ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
        //     Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
        //     v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
        //     return insets;
        // });

        // 🔹 Get the buttons from XML
        Button studentBtn = findViewById(R.id.studentBtn);
        Button driverBtn = findViewById(R.id.driverBtn);

        // 🔹 When STUDENT button is clicked → go to Student screen
        studentBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityRoleSelectionActivity.this, StudentRouteListActivity.class);
            startActivity(intent);
        });

        // 🔹 When DRIVER button is clicked → go to Driver Login screen
        driverBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityRoleSelectionActivity.this, DriverLoginActivity.class);
            startActivity(intent);
        });
    }
}
