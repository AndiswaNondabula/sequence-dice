package Server;

import SharedByClientAndServer.GameCommand;
import SharedByClientAndServer.GameCommandType;
import SharedByClientAndServer.PlayerInfo;
import SharedByClientAndServer.Subscriber;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class GameSession implements Runnable, Subscriber {

    private final int gameId;
    private final List<GamePlayer> players;
    private final PubSubBroker broker;
    private final String commandTopic;
    private final String eventTopic;
    private volatile boolean running;

    private boolean determiningStartingPlayer;
    private List<GamePlayer> startingRollPlayers;
    private Map<Integer, Integer> startingRolls;
    private int startingRollIndex;

    private int currentPlayerIndex;

    public GameSession(int gameId, List<GamePlayer> players) {
        this.gameId = gameId;
        this.players = players;
        broker = PubSubBroker.getInstance();

        commandTopic = "sequence.game." + gameId + ".commands";
        eventTopic = "sequence.game." + gameId + ".events";

        determiningStartingPlayer = true;
        startingRollPlayers = new ArrayList<>(players);
        startingRolls = new HashMap<>();
        startingRollIndex = 0;
        currentPlayerIndex = 0;
    }

    @Override
    public void run() {
        running = true;

        broker.subscribe(commandTopic, this);

        System.out.println(
                "Game " + gameId + " started with " + players.size() + " players."
        );

        sendGameStarted();
        sendStartingRollTurn();

        while (running) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }

        broker.unsubscribe(commandTopic, this);

        System.out.println("Game " + gameId + " ended.");
    }

    private void sendGameStarted() {
        ArrayList<PlayerInfo> playerInfos = new ArrayList<>();

        for (GamePlayer player : players) {
            playerInfos.add(
                    new PlayerInfo(
                            player.getClientId(),
                            player.getName(),
                            player.getColour()
                    )
            );
        }

        int firstRoller = startingRollPlayers.get(0).getClientId();

        for (GamePlayer player : players) {
            Map<String, Object> params = new HashMap<>();

            params.put("gameId", gameId);
            params.put("players", playerInfos);
            params.put("commandTopic", commandTopic);
            params.put("eventTopic", eventTopic);
            params.put("currentPlayerId", firstRoller);

            broker.publish(
                    0,
                    personalTopic(player.getClientId()),
                    params
            );
        }
    }

    @Override
    public synchronized void onPublished(
            Object publisher,
            String topic,
            Map<String, Object> params
    ) {
        if (!running) {
            return;
        }

        if (!commandTopic.equals(topic)) {
            return;
        }

        if (!(publisher instanceof Integer)) {
            return;
        }

        Object object = params.get("command");

        if (!(object instanceof GameCommand)) {
            return;
        }

        int clientId = (Integer) publisher;
        GameCommand command = (GameCommand) object;

        if (command.getPlayerId() != clientId) {
            System.out.println("Rejected spoofed command.");
            return;
        }

        if (determiningStartingPlayer) {
            if (command.getType() == GameCommandType.START_ROLL_REQUEST) {
                handleStartingRollRequest(clientId);
            }

            return;
        }

        if (!isCurrentPlayer(clientId)) {
            System.out.println(
                    "Rejected command from client " + clientId + ": not their turn."
            );
            return;
        }

        switch (command.getType()) {
            case ROLL_DICE:
                handleNormalRoll(clientId);
                break;

            case PLACE_TOKEN:
            case REMOVE_TOKEN:
            case REPLACE_TOKEN:
            case SKIP_TURN:
                broadcast(command);
                advanceTurn();
                break;

            case GAME_OVER:
                broadcast(command);
                running = false;
                break;

            default:
                break;
        }
    }

    private void sendStartingRollTurn() {
        if (!determiningStartingPlayer) {
            return;
        }

        GamePlayer roller = startingRollPlayers.get(startingRollIndex);

        GameCommand command = new GameCommand(GameCommandType.START_ROLL_TURN, gameId, roller.getClientId());
        command.put("currentPlayerId", roller.getClientId());

        broadcast(command);

        System.out.println(roller.getName() + " (Client " + roller.getClientId() + ") must roll for start.");
    }

    private void handleStartingRollRequest(int clientId) {
        if (!determiningStartingPlayer) {
            return;
        }

        GamePlayer expectedPlayer = startingRollPlayers.get(startingRollIndex);

        if (expectedPlayer.getClientId() != clientId) {
            System.out.println("Rejected starting roll from client " + clientId);
            return;
        }

        int die1 = ThreadLocalRandom.current().nextInt(1, 7);
        int die2 = ThreadLocalRandom.current().nextInt(1, 7);
        int total = die1 + die2;

        startingRolls.put(clientId, total);

        System.out.println(expectedPlayer.getName() + " rolled " + die1 + " + " + die2 + " = " + total);

        GameCommand result = new GameCommand(
                GameCommandType.START_ROLL_RESULT,
                gameId,
                clientId
        );

        result.put("die1", die1);
        result.put("die2", die2);
        result.put("total", total);

        broadcast(result);

        startingRollIndex++;

        if (startingRollIndex < startingRollPlayers.size()) {
            sendStartingRollTurn();
            return;
        }

        evaluateStartingRolls();
    }

    private void evaluateStartingRolls() {
        int highestRoll = Integer.MIN_VALUE;
        List<GamePlayer> highestPlayers = new ArrayList<>();

        for (GamePlayer player : startingRollPlayers) {
            Integer total = startingRolls.get(player.getClientId());

            if (total == null) {
                continue;
            }

            if (total > highestRoll) {
                highestRoll = total;
                highestPlayers.clear();
                highestPlayers.add(player);
            } else if (total == highestRoll) {
                highestPlayers.add(player);
            }
        }

        if (highestPlayers.size() == 1) {
            GamePlayer startingPlayer = highestPlayers.get(0);

            determiningStartingPlayer = false;

            currentPlayerIndex = players.indexOf(startingPlayer);

            GameCommand selected = new GameCommand(GameCommandType.STARTING_PLAYER_SELECTED, gameId, startingPlayer.getClientId());

            selected.put("currentPlayerId", startingPlayer.getClientId());
            selected.put("name", startingPlayer.getName());
            selected.put("highestRoll", highestRoll);

            broadcast(selected);

            System.out.println(startingPlayer.getName() + " won the starting roll with " + highestRoll + " and starts Game " + gameId);

            return;
        }

        System.out.println("Starting-roll tie between " + highestPlayers.size() + " players. Rerolling.");

        startingRollPlayers = new ArrayList<>(highestPlayers);
        startingRolls.clear();
        startingRollIndex = 0;

        sendStartingRollTurn();
    }

    private void handleNormalRoll(int playerId) {
        int die1 = ThreadLocalRandom.current().nextInt(1, 7);
        int die2 = ThreadLocalRandom.current().nextInt(1, 7);

        GameCommand command = new GameCommand(GameCommandType.ROLL_DICE, gameId, playerId);

        command.put("die1", die1);
        command.put("die2", die2);
        command.put("total", die1 + die2);

        broadcast(command);

        System.out.println("Client " + playerId + " rolled " + die1 + " + " + die2 + " = " + (die1 + die2));
    }

    private void advanceTurn() {
        currentPlayerIndex++;

        if (currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }

        int nextPlayerId = players.get(currentPlayerIndex).getClientId();

        GameCommand command = new GameCommand(
                GameCommandType.NEXT_TURN,
                gameId,
                nextPlayerId
        );

        command.put("currentPlayerId", nextPlayerId);

        broadcast(command);
    }

    private boolean isCurrentPlayer(int clientId) {
        return players.get(currentPlayerIndex).getClientId() == clientId;
    }

    private void broadcast(GameCommand command) {
        Map<String, Object> params = new HashMap<>();

        params.put("command", command);

        broker.publish(
                0,
                eventTopic,
                params
        );
    }

    private String personalTopic(int clientId) {
        return "sequence.client." + clientId;
    }

    public void playerDisconnected(int clientId) {
        if (!running) {
            return;
        }

        GameCommand command = new GameCommand(
                GameCommandType.PLAYER_DISCONNECTED,
                gameId,
                clientId
        );

        command.put("clientId", clientId);

        broadcast(command);

        running = false;
    }

    public int getGameId() {
        return gameId;
    }
}
