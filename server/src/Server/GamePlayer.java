package Server;

import SharedByClientAndServer.GameCommand;

public class GamePlayer {
    private final int clientId;
    private String name;
    private String colour;

    public GamePlayer(int clientId, String name, String colour){
        this.clientId = clientId;
        this.name = name;
        this.colour = colour;
    }


    public GamePlayer(int clientId, String name){
        this.clientId = clientId;
        this.name = name;
    }

    public int getClientId(){
        return clientId;
    }

    public String getName(){
        return name;
    }

    public String getColour(){
        return colour;
    }

    public void setColour(String colour){
        this.colour = colour;
    }
}
