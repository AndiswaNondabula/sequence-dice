package com.example.sequencediceprac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SetupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_setup);

        Toast.makeText(this, "SetupActivity loaded", Toast.LENGTH_LONG).show();

        Button twoPlayersButton = findViewById(R.id.twoPlayersButton);
        Button threePlayersButton = findViewById(R.id.threePlayersButton);
        Button fourPlayersButton = findViewById(R.id.fourPlayersButton);

        twoPlayersButton.setOnClickListener(v -> {
            Toast.makeText(this, "2 Players clicked", Toast.LENGTH_SHORT).show();
            openPlayerSetup(2);
        });

        threePlayersButton.setOnClickListener(v -> {
            Toast.makeText(this, "3 Players clicked", Toast.LENGTH_SHORT).show();
            openPlayerSetup(3);
        });

        fourPlayersButton.setOnClickListener(v -> {
            Toast.makeText(this, "4 Players clicked", Toast.LENGTH_SHORT).show();
            openPlayerSetup(4);
        });
    }

    private void openPlayerSetup(int numberOfPlayers) {

        GameManager.newGame();

        Intent intent = new Intent(SetupActivity.this, PlayerSetupActivity.class);
        intent.putExtra("NUMBER_OF_PLAYERS", numberOfPlayers);
        startActivity(intent);
    }
}