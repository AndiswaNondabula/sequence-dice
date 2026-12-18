package com.example.sequencediceprac1;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import SharedByClientAndServer.GameCommand;
import SharedByClientAndServer.PlayerInfo;

import network.GameNetworkListener;
import network.NetworkGameManager;


public class NetworkLobbyActivity extends AppCompatActivity implements GameNetworkListener {

    private EditText playerNameInput;
    private Button findGameButton;
    private TextView waitingText;
    private NetworkGameManager network;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network_lobby);
        playerNameInput = findViewById(R.id.playerNameInput);
        findGameButton = findViewById(R.id.findGameButton);
        waitingText = findViewById(R.id.waitingText);
        network = NetworkGameManager.getInstance();
        network.setListener(this);
        findGameButton.setOnClickListener(v -> findGame());
    }


    private void findGame() {

        String playerName = playerNameInput.getText().toString().trim();
        if (playerName.isEmpty()) {
            Toast.makeText(this, "Enter your name.", Toast.LENGTH_SHORT).show();
            return;
        }
        findGameButton.setEnabled(false);
        waitingText.setText("Connecting...");

        network.connectAndJoin("10.0.2.2", 5050, playerName);
    }


    @Override
    public void onWaiting(int currentPlayers, int requiredPlayers) {
        runOnUiThread(() -> {
            waitingText.setText("Waiting for players...\n" + currentPlayers + " / " + requiredPlayers);
        });
    }


    @Override
    public void onGameStarted(int gameId, List<PlayerInfo> players, int currentPlayerId) {

        runOnUiThread(() -> {

            NetworkGameSetup.setPlayers(players);
            NetworkGameSetup.setCurrentPlayerId(currentPlayerId);
            GameManager.newGame();
            Intent intent = new Intent(NetworkLobbyActivity.this, GameActivity.class);

            startActivity(intent);
            finish();
        });
    }


    @Override
    public void onGameCommand(GameCommand command) {
    }


    @Override
    public void onConnectionLost() {
        runOnUiThread(() -> {
            Toast.makeText(this, "Connection to server lost.", Toast.LENGTH_LONG).show();

            waitingText.setText("Disconnected.");
            findGameButton.setEnabled(true);
        });
    }
}