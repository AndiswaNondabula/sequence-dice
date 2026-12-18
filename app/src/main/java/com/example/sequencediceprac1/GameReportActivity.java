package com.example.sequencediceprac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import model.Player;
import model.SequenceDice;
import model.Team;

public class GameReportActivity extends AppCompatActivity {

    private TextView winnerText;
    private TextView roundsText;
    private TextView tokensPlacedText;
    private TextView tokensRemovedText;
    private TextView sequencesText;

    private Button mainMenuButton;
    private Button playAgainButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_game_report);
        winnerText = findViewById(R.id.winnerText);
        roundsText = findViewById(R.id.roundsText);
        tokensPlacedText = findViewById(R.id.tokensPlacedText);
        tokensRemovedText = findViewById(R.id.tokensRemovedText);
        sequencesText = findViewById(R.id.sequencesText);

        mainMenuButton = findViewById(R.id.mainMenuButton);
        playAgainButton = findViewById(R.id.playAgainButton);
        SequenceDice game = GameManager.getGame();

        showReport(game);

        mainMenuButton.setOnClickListener(v -> {

            Intent intent = new Intent(GameReportActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(intent);
            finish();
        });

        playAgainButton.setOnClickListener(v -> {

            Intent intent = new Intent(GameReportActivity.this, SetupActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void showReport(SequenceDice game) {

        if (game.isTeamGame() && game.getWinningTeam() != null) {
            Team winningTeam = game.getWinningTeam();
            winnerText.setText("TEAM " + winningTeam.getColor() + " WINS!");

        } else if (game.getWinner() != null) {
            winnerText.setText(game.getWinner().getName() + " WINS!");
        }

        roundsText.setText("Rounds Played: " + game.getRoundsPlayed());

        tokensPlacedText.setText("Tokens Placed: " + game.getTokensPlaced());

        tokensRemovedText.setText("Tokens Removed: " + game.getTokensRemoved());

        StringBuilder sequenceReport =
                new StringBuilder();

        if (game.isTeamGame()) {

            for (Team team : game.getTeams()) {
                sequenceReport.append("Team ").append(team.getColor()).append(": ").append(game.getLongestSequence(team)).append("\n");
            }

        } else {

            for (Player player : game.getPlayers()) {

                sequenceReport.append(player.getName()).append(": ").append(game.getLongestSequence(player)).append("\n");
            }
        }

        sequencesText.setText(
                sequenceReport.toString()
        );
    }
}