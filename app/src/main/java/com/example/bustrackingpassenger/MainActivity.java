package com.example.bustrackingpassenger;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Directly open Home screen
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
