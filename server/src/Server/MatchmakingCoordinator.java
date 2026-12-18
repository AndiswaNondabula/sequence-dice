package Server;

import SharedByClientAndServer.*;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class MatchmakingCoordinator implements Runnable, Subscriber {

    public static final String JOIN_TOPIC = "sequence.join";

    private final PubSubBroker broker;

    private final BlockingQueue<GamePlayer> waitingPlayers;

    private final AtomicInteger nextGameId;

    private final Random random;

    private volatile boolean running;


    public MatchmakingCoordinator() {
        broker = PubSubBroker.getInstance();
        waitingPlayers = new LinkedBlockingQueue<>();
        nextGameId = new AtomicInteger(1);
        random = new Random();
    }


    @Override
    public void run() {

        running = true;
        broker.subscribe(JOIN_TOPIC, this);
        System.out.println("Sequence-Dice matchmaking started.");

        while (running) {
            try {
                int requiredPlayers = random.nextInt(3) + 2;
                System.out.println("Next game requires " + requiredPlayers + " players.");
                List<GamePlayer> players = new ArrayList<>();

                for (int i = 0; i < requiredPlayers; i++) {
                    GamePlayer player = waitingPlayers.take();
                    players.add(player);
                    sendWaitingMessage(player, players.size(), requiredPlayers);
                }

                assignColours(players);

                int gameId = nextGameId.getAndIncrement();

                GameSession session = new GameSession(gameId, players);
                Thread gameThread = new Thread(session, "Game-" + gameId);
                gameThread.start();

            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }


    @Override
    public void onPublished(
            Object publisher,
            String topic,
            Map<String, Object> params) {

        if (!JOIN_TOPIC.equals(topic)) {
            return;
        }

        if (!(publisher instanceof Integer)) {
            return;
        }

        int clientId = (Integer) publisher;
        String name = (String) params.get("name");


        GamePlayer player = new GamePlayer(clientId, name);

        boolean alreadyWaiting = waitingPlayers.stream().anyMatch(p -> p.getClientId() == clientId);


        if (!alreadyWaiting) {
            waitingPlayers.offer(player);
            System.out.println(name + " (" + clientId + ") joined matchmaking.");
        }
    }


    private void assignColours(List<GamePlayer> players) {

        if (players.size() == 4) {
            players.get(0).setColour("RED");
            players.get(1).setColour("BLUE");
            players.get(2).setColour("RED");
            players.get(3).setColour("BLUE");

            return;
        }


        String[] colours = {
                "RED",
                "BLUE",
                "GREEN",
                "YELLOW"
        };

        for (int i = 0; i < players.size(); i++) {
            players.get(i).setColour(colours[i]);
        }
    }


    private void sendWaitingMessage(GamePlayer player, int currentCount, int requiredPlayers) {
        Map<String, Object> params = new HashMap<>();

        params.put("current", currentCount);
        params.put("required", requiredPlayers);
        broker.publish(0, personalTopic(player.getClientId()), params);
    }


    private String personalTopic(int clientId) {

        return "sequence.client." + clientId;
    }


    public void stopCoordinator() {
        running = false;
        broker.unsubscribe(this);
    }
}