package network;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import SharedByClientAndServer.GameCommand;
import SharedByClientAndServer.GameCommandType;
import SharedByClientAndServer.PlayerInfo;
import SharedByClientAndServer.Subscriber;

public class NetworkGameManager {
    private static NetworkGameManager instance;
    private final BrokerClient client;
    private int gameId = -1;
    private String commandTopic;
    private String eventTopic;
    private Subscriber personalSubscriber;
    private Subscriber gameSubscriber;
    private GameNetworkListener listener;


    private NetworkGameManager() {
        client = new BrokerClient();
    }


    public static synchronized NetworkGameManager getInstance() {
        if (instance == null) {
            instance = new NetworkGameManager();
        }
        return instance;
    }


    public void setListener(GameNetworkListener listener) {
        this.listener = listener;
    }


    public void connectAndJoin(String serverAddress, int port, String playerName) {

        new Thread(() -> {

            client.connect(serverAddress, port);

            while (client.isConnected() && client.getClientId() == 0) {

                try {
                    Thread.sleep(20);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }


            if (!client.isConnected()) {
                notifyConnectionLost();
                return;
            }

            subscribeToPersonalTopic();
            Map<String, Object> params = new HashMap<>();
            params.put("name", playerName);
            client.publish("sequence.join", params);
        }).start();
    }


    private void subscribeToPersonalTopic() {

        String topic = "sequence.client." + client.getClientId();

        personalSubscriber = (publisher, receivedTopic, params) -> {

                    if (params.containsKey("gameId")) {

                        gameId = (Integer) params.get("gameId");
                        commandTopic = (String) params.get("commandTopic");


                        eventTopic = (String) params.get("eventTopic");

                        @SuppressWarnings("unchecked")
                        List<PlayerInfo> players = (List<PlayerInfo>) params.get("players");
                        int currentPlayerId = (Integer) params.get("currentPlayerId");
                        subscribeToGameEvents();

                        if (listener != null) {
                            listener.onGameStarted(gameId, players, currentPlayerId);
                        }

                        return;
                    }
                    if (params.containsKey("current") && params.containsKey("required")) {

                        int current = (Integer) params.get("current");
                        int required = (Integer) params.get("required");

                        if (listener != null) {
                            listener.onWaiting(current, required);
                        }
                    }
                };


        client.subscribe(topic, personalSubscriber);
    }


    private void subscribeToGameEvents() {

        if (eventTopic == null) {
            return;
        }

        gameSubscriber = (publisher, topic, params) -> {

                    Object object = params.get("command");

                    if (!(object instanceof GameCommand)) {return;}

                    GameCommand command = (GameCommand) object;
                    if (listener != null) {
                        listener.onGameCommand(command);
                    }
                };
        client.subscribe(eventTopic, gameSubscriber);
    }


    public void sendCommand(GameCommand command) {

        if (!client.isConnected() || commandTopic == null) {
            return;
        }


        Map<String, Object> params = new HashMap<>();
        params.put("command", command);

        client.publish(commandTopic, params);
    }


    public void requestRoll() {
        GameCommand command = new GameCommand(GameCommandType.ROLL_DICE, gameId, client.getClientId());
        sendCommand(command);
    }


    public int getClientId() {
        return client.getClientId();
    }

    public int getGameId() {
        return gameId;
    }


    public boolean isConnected() {
        return client.isConnected();
    }


    public void disconnect() {
        client.disconnect();
        gameId = -1;
        commandTopic = null;
        eventTopic = null;
        listener = null;
    }


    private void notifyConnectionLost() {
        if (listener != null) {
            listener.onConnectionLost();
        }
    }
}