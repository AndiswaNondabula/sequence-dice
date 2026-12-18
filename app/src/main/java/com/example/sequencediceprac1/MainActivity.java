package com.example.sequencediceprac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        Button startGameButton = findViewById(R.id.startGameButton);

        Button exitButton = findViewById(R.id.exitButton);

        startGameButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NetworkLobbyActivity.class);startActivity(intent);});

        exitButton.setOnClickListener(v -> {
            finish();
        });

        Button leaderBoardButton = findViewById(R.id.viewLeaderBoardButton);

        leaderBoardButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LeaderBoardActivity.class);
            startActivity(intent);
        });

        Button readRulesButton  = findViewById(R.id.readRulesButton);
        readRulesButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RulesActivity.class);
            startActivity(intent);
        });

    }
}