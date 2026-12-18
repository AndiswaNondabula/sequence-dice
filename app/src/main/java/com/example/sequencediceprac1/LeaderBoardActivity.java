package com.example.sequencediceprac1;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class LeaderBoardActivity extends AppCompatActivity {

    private RecyclerView rvLeaderboard;
    private ArrayList<LeaderBoardEntry> leaderboardEntries;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leader_board);

        rvLeaderboard = findViewById(R.id.rvLeaderboard);
        Button btnBack = findViewById(R.id.btnBack);

        leaderboardEntries = LeaderboardManager.loadLeaderBoard(this);

        rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));

        LeaderboardAdapter adapter = new LeaderboardAdapter(leaderboardEntries);
        rvLeaderboard.setAdapter(adapter);

        btnBack.setOnClickListener(v -> {
            finish();
        });


    }
}