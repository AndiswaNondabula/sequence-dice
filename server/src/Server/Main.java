package Server;

public class Main {

    public static void main(String[] args) {

        PubSubBroker broker = PubSubBroker.getInstance();
        BrokerServer brokerServer = new BrokerServer(5050, broker);
        brokerServer.start();
        MatchmakingCoordinator matchmaking = new MatchmakingCoordinator();
        Thread matchmakingThread = new Thread(matchmaking, "Matchmaking");

        matchmakingThread.start();

        System.out.println("Sequence-Dice server running on port 5050.");
    }
}