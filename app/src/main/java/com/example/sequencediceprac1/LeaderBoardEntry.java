package com.example.sequencediceprac1;

public class LeaderBoardEntry {
    private String playerName;
    private int wins;

    public LeaderBoardEntry(String playerName, int wins) {
        this.playerName = playerName;
        this.wins = wins;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }
}
