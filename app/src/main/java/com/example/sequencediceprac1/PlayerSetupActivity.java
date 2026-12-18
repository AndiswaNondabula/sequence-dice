package com.example.sequencediceprac1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import enums.TokenColor;
import model.Player;
import model.SequenceDice;
import model.Team;

public class PlayerSetupActivity extends AppCompatActivity {

    private SequenceDice game;

    private int numberOfPlayers;
    private int currentPlayer = 1;

    private Team team1;
    private Team team2;

    private EditText playerNameInput;
    private TextView playerNumberText;

    private String selectedColour;
    private final List<String> usedColours = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_player_setup);

        numberOfPlayers = getIntent().getIntExtra("NUMBER_OF_PLAYERS", 2);
        game = GameManager.getGame();
        createTeams();

        playerNameInput = findViewById(R.id.playerNameInput);
        playerNumberText = findViewById(R.id.playerNumberText);

        Button redButton = findViewById(R.id.redButton);
        Button blueButton = findViewById(R.id.blueButton);
        Button greenButton = findViewById(R.id.greenButton);
        Button yellowButton = findViewById(R.id.yellowButton);
        Button continueButton = findViewById(R.id.continueButton);

        // Create teams if this is a 4-player game


        // Colour buttons
        redButton.setOnClickListener(v -> {
            selectedColour = "RED";
            Toast.makeText(this, "RED selected", Toast.LENGTH_SHORT).show();
        });

        blueButton.setOnClickListener(v -> {
            selectedColour = "BLUE";
            Toast.makeText(this, "BLUE selected", Toast.LENGTH_SHORT).show();
        });

        greenButton.setOnClickListener(v -> {
            selectedColour = "GREEN";
            Toast.makeText(this, "GREEN selected", Toast.LENGTH_SHORT).show();
        });

        yellowButton.setOnClickListener(v -> {
            selectedColour = "YELLOW";
            Toast.makeText(this, "YELLOW selected", Toast.LENGTH_SHORT).show();
        });

        // Continue
        continueButton.setOnClickListener(v -> {
            saveCurrentPlayer();
        });

        // 4-player game = teams
        if (numberOfPlayers == 4) {
            greenButton.setVisibility(View.GONE);
            yellowButton.setVisibility(View.GONE);

            redButton.setEnabled(false);
            blueButton.setEnabled(false);

            redButton.setText("TEAM 1 - RED");
            blueButton.setText("TEAM 2 - BLUE");

            selectedColour = "RED";
            Toast.makeText(this, "Player 1 is Team RED", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveCurrentPlayer() {
        String name = playerNameInput.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a player name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (numberOfPlayers == 4) {
            if (currentPlayer == 1 || currentPlayer == 3) {
                selectedColour = "RED";
            } else {
                selectedColour = "BLUE";
            }
        }

        if (selectedColour == null) {
            Toast.makeText(this, "Please choose a colour", Toast.LENGTH_SHORT).show();
            return;
        }

        if (numberOfPlayers != 4 && usedColours.contains(selectedColour)) {
            Toast.makeText(this, selectedColour + " has already been chosen. Choose another colour.", Toast.LENGTH_SHORT).show();
            return;
        }

        Player player = new Player(name, selectedColour);


        if (numberOfPlayers == 4) {
            if (selectedColour.equals("RED")) {
                player.setTeam(team1);
                team1.addPlayer(player);
            } else {
                player.setTeam(team2);
                team2.addPlayer(player);
            }
        }

        game.addPlayer(player);

        if(numberOfPlayers!=4){
            usedColours.add(selectedColour);
        }

        if (currentPlayer < numberOfPlayers) {
            currentPlayer++;

            playerNumberText.setText("Player " + currentPlayer);
            playerNameInput.setText("");
            selectedColour = null;

            if (numberOfPlayers == 4) {
                if (currentPlayer == 1 || currentPlayer == 3) {
                    selectedColour = "RED";
                    Toast.makeText(this, "Player " + currentPlayer + " is Team RED", Toast.LENGTH_SHORT).show();
                } else {
                    selectedColour = "BLUE";
                    Toast.makeText(this, "Player " + currentPlayer + " is Team BLUE", Toast.LENGTH_SHORT).show();
                }
            }

        } else {
            openGame();
        }
    }

    private void openGame() {
        game.startGame();
        Intent intent = new Intent(PlayerSetupActivity.this, GameActivity.class);
        startActivity(intent);
        finish();
    }

    private void createTeams() {
        if (numberOfPlayers == 4) {
            team1 = new Team(1, TokenColor.RED);
            team2 = new Team(2, TokenColor.BLUE);
            game.addTeam(team1);
            game.addTeam(team2);
        }
    }
}