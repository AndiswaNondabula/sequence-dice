package model;

public class Player {
    private String name;
    private String tokenColor;
    private int playerId;
    private static int nextId = 1;
    Team team;

    public Player(String name, String tokenColor){
        this.name = name;
        this.tokenColor = tokenColor;
        this.playerId = nextId++;
    }

    public Player(String name){
        this.name = name;
        this.playerId = nextId++;
    }

    public String getTokenColor() {
        return tokenColor;
    }
    public void setName(String name){
        this.name = name;
    }

    public String getName(){
        return name;
    }

    private int getPlayerId(){
        return playerId;
    }

    public Team getTeam(){

        return team;
    }

    public void setTeam(Team team){
        this.team = team;
    }


}
