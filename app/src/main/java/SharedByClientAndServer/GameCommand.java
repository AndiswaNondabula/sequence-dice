package SharedByClientAndServer;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class GameCommand implements Serializable {
    private GameCommandType type;
    private int gameId;
    private int playerId;

    private Map<String, Object> data;

    public GameCommand(GameCommandType type, int gameId, int playerId){
        this.type = type;
        this.gameId = gameId;
        this.playerId = playerId;
        data = new HashMap<>();
    }

    public GameCommandType getType(){
        return type;
    }

    public int getGameId(){
        return gameId;
    }

    public int getPlayerId(){
        return playerId;
    }

    public void put(String key, Object value){
        data.put(key, value);
    }

    public Object get(String key){
        return data.get(key);
    }

    public int getInt(String key){
        return (Integer) data.get(key);
    }

    public String getString(String key){
        return (String) data.get(key);
    }

    public boolean getBoolean(String key){
        return (Boolean) data.get(key);
    }

    public Map<String, Object> getData(){
        return data;
    }

}
