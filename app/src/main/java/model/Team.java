package model;

import enums.TokenColor;

import java.util.ArrayList;
import java.util.List;

public class Team {
    private int teamId;
    private List<Player> players;
    private TokenColor color;

    public Team(int teamId, TokenColor color){
        this.teamId = teamId;
        this.color = color;
        this.players = new ArrayList<>();
    }

    public void addPlayer(Player player){
        players.add(player);
    }

    public List<Player> getPlayers(){
        return players;
    }

    public int getTeamId(){
        return teamId;
    }

    public TokenColor getColor(){
        return color;
    }


}
