package com.example.sequencediceprac1;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

public class LeaderboardManager {
    private static final String PREF_NAME = "LeaderboardPrefs";

    public static void recordWin(Context context, String playerName){
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int currWins = prefs.getInt(playerName, 0);
        prefs.edit().putInt(playerName, currWins + 1).apply();
    }

    public static ArrayList<LeaderBoardEntry> loadLeaderBoard(Context context){
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Map<String, ?> allEntries = prefs.getAll();
        ArrayList<LeaderBoardEntry> leaderBoard = new ArrayList<>();
        for(Map.Entry<String, ?> entry: allEntries.entrySet()){
            String playerName = entry.getKey();
            int wins = (int) entry.getValue();
            leaderBoard.add(new LeaderBoardEntry(playerName, wins));
        }

        Collections.sort(leaderBoard, (a, b) -> Integer.compare(b.getWins(), a.getWins()));

        if(leaderBoard.size()>10){
            return new ArrayList<>(leaderBoard.subList(0, 10));
        }
        return leaderBoard;


}}
