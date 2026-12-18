package SharedByClientAndServer;

import java.io.Serializable;

public class PlayerInfo implements Serializable {
    private final int clientId;
    private final String name;
    private final String colour;
    public PlayerInfo(int clientId, String name, String colour){
        this.clientId = clientId;
        this.name = name;
        this.colour = colour;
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

    @Override
    public String toString(){
        return name + " [" +colour+ "] Client " + clientId;
    }
}
