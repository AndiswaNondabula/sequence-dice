package com.example.sequencediceprac1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RulesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rules);

        Button watchVideoButton = findViewById(R.id.watchVideoButton);
        watchVideoButton.setOnClickListener(v ->{
            Uri videoUri = Uri.parse("https://www.youtube.com/watch?v=3o3EWAIfU10");
            Intent intent = new Intent(Intent.ACTION_VIEW, videoUri);
            startActivity(intent);
        });
    }

}