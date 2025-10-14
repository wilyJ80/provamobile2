package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button button = (Button) findViewById(R.id.btn1);
        button.setOnClickListener(v -> {
            var intent = new Intent(getApplicationContext(), MainActivity2.class);
            startActivity(intent);
        });

        Button button2 = (Button) findViewById(R.id.btn2);
        button2.setOnClickListener(v -> {
            var intent = new Intent(getApplicationContext(), MainActivity3.class);
            startActivity(intent);
        });

        Button button3 = (Button) findViewById(R.id.btn3);
        button3.setOnClickListener(v -> {
            var intent = new Intent(getApplicationContext(), MainActivity6.class);
            startActivity(intent);
        });
    }
}