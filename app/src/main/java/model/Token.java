package model;

import enums.TokenColor;

public class Token {
    private Player playerOwner;
    private Team teamOwner;
    private TokenColor color;

    public Token(Player playerOwner, TokenColor color){
        this.playerOwner = playerOwner;
        this.color = color;
    }

    public Token(Player playerOwner){
        this.playerOwner = playerOwner;
    }

    public Player getPlayerOwner(){
        return this.playerOwner;
    }

    public Team getTeamOwner(){
        return this.teamOwner;
    }

    public TokenColor getColor(){
        return color;
    }
}
