package com.example.sequencediceprac1;

import java.util.ArrayList;
import java.util.List;

import SharedByClientAndServer.PlayerInfo;

public class NetworkGameSetup {
    private static List<PlayerInfo> players = new ArrayList<>();
    private static int currentPlayerId = -1;

    private NetworkGameSetup(){

    }

    public static void setPlayers(List<PlayerInfo> playerList){
        players = new ArrayList<>(playerList);
    }

    public static List<PlayerInfo> getPlayers(){
        return new ArrayList<>(players);
    }

    public static void setCurrentPlayerId(int playerId){
        currentPlayerId = playerId;
    }

    public static int getCurrentPlayerId(){
        return currentPlayerId;
    }

    public static void clear(){
        players.clear();
        currentPlayerId = -1;
    }
}
