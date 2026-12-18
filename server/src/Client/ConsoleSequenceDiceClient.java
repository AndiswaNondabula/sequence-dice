package Client;

import SharedByClientAndServer.GameCommand;
import SharedByClientAndServer.GameCommandType;
import SharedByClientAndServer.PlayerInfo;
import SharedByClientAndServer.Subscriber;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static java.lang.Thread.sleep;

public class ConsoleSequenceDiceClient {
    private BrokerClient client;
    private Scanner scanner;
    private int gameId = -1;
    private int currentPlayerId = -1;

    private String commandTopic;
    private String eventTopic;
    private volatile boolean determiningStartingPlayer = true;

    public ConsoleSequenceDiceClient(){
        client = new BrokerClient();
        scanner = new Scanner(System.in);
    }

    public void start() throws InterruptedException {
        System.out.println("Player name: ");
        String name = scanner.nextLine();
        client.connect("localhost", 5050);

        while(client.isConnected()&&client.getClientId() ==0){
            sleep(20);
        }

        if(!client.isConnected()){
            System.out.println("Could not connect.");
            return;
        }

        String personalTopic = "sequence.client."+client.getClientId();
        Subscriber personalSubscriber = this::processPersonalMessage;

        client.subscribe(personalTopic, personalSubscriber);
        Map<String, Object> join = new HashMap<>();

        join.put("name", name);
        client.publish("sequence.join", join);
        System.out.println("Waiting for a game...");

        while(client.isConnected()){
            sleep(500);
        }
    }

    private void processPersonalMessage(Object publisher, String topic, Map<String, Object> params){
        if(params.containsKey("current")){
            System.out.println("Waiting: " + params.get("current") + "/" + params.get("required"));
            return;
        }

        if(!params.containsKey("gameId")){
            return;
        }

        gameId = (Integer) params.get("gameId");
        currentPlayerId = (Integer) params.get("currentPlayerId");
        commandTopic = (String) params.get("commandTopic");
        eventTopic = (String) params.get("eventTopic");

        @SuppressWarnings("unchecked")
        List<PlayerInfo> players = (List<PlayerInfo>) params.get("players");

        System.out.println();
        System.out.println("GAME " + gameId + " STARTED");

        for(PlayerInfo player: players){
            System.out.println(player.getClientId() + " - " + player.getName() + " - " + player.getColour());
        }
        client.subscribe(eventTopic, this::processPersonalMessage);
        showTurn();
    }

    private void processGameMessage(Object publisher, String topic, Map<String, Object> params){
        Object object = params.get("command");

        if(!(object instanceof GameCommand)){
            return;
        }

        GameCommand command = (GameCommand) object;

        switch(command.getType()){

            case ROLL_DICE:
                System.out.println("Player " + command.getPlayerId() + " rolled " + command.getInt("die1") + " and " + command.getInt("die2"));
                break;

            case PLACE_TOKEN:
                System.out.println("Token placed at row " + command.getInt("row") + ", column " + command.getInt("column"));
                break;

            case REMOVE_TOKEN:
                System.out.println("Token removed.");
                break;

            case REPLACE_TOKEN:
                System.out.println("Token replaced.");
                break;

            case NEXT_TURN:
                currentPlayerId = command.getInt("currentPlayerId");
                showTurn();
                break;

            case GAME_OVER:
                System.out.println("Game over.");
                client.disconnect();
                break;

            case PLAYER_DISCONNECTED:
                System.out.println("A player disconnected. Game ended.");
                client.disconnect();
                break;

            case START_ROLL_TURN:

                currentPlayerId =
                        command.getInt(
                                "currentPlayerId"
                        );


                if (currentPlayerId
                        == client.getClientId()) {

                    showStartingRollMenu();

                }
                else {

                    System.out.println(
                            "Waiting for player "
                                    + currentPlayerId
                                    + " to make their starting roll..."
                    );
                }

                break;


            case START_ROLL_RESULT:

                int startDie1 =
                        command.getInt(
                                "die1"
                        );

                int startDie2 =
                        command.getInt(
                                "die2"
                        );

                int startTotal =
                        command.getInt(
                                "total"
                        );


                System.out.println(
                        "Player "
                                + command.getPlayerId()
                                + " starting roll: "
                                + startDie1
                                + " + "
                                + startDie2
                                + " = "
                                + startTotal
                );

                break;


            case STARTING_PLAYER_SELECTED:

                determiningStartingPlayer =
                        false;


                currentPlayerId =
                        command.getInt(
                                "currentPlayerId"
                        );


                String startingName =
                        command.getString(
                                "name"
                        );


                int highest =
                        command.getInt(
                                "highestRoll"
                        );


                System.out.println();
                System.out.println(
                        startingName
                                + " rolled highest with "
                                + highest
                                + " and starts!"
                );


                showTurn();

                break;

            default:
                break;
        }
    }

    private void showTurn() {

        if (currentPlayerId != client.getClientId()) {
            System.out.println("Waiting for another player...");
            return;
        }

        new Thread(() -> {

            System.out.println();

            System.out.println("YOUR TURN");

            System.out.println("1 - Roll dice");

            System.out.println("2 - Place token");

            System.out.println("3 - Remove token");

            System.out.println("4 - Replace token");

            String option = scanner.nextLine();

            switch (option) {

                case "1":
                    GameCommand roll = new GameCommand(GameCommandType.ROLL_DICE, gameId, client.getClientId());
                    send(roll);
                    break;

                case "2":
                    sendPositionCommand(GameCommandType.PLACE_TOKEN);break;

                case "3":
                    sendPositionCommand(GameCommandType.REMOVE_TOKEN);
                    break;

                case "4":
                    sendPositionCommand(GameCommandType.REPLACE_TOKEN);
                    break;

                default:
                    System.out.println("Invalid option.");
                    showTurn();
                    break;
            }
        }).start();

    }

    private void sendPositionCommand(GameCommandType type) {

        System.out.print("Row (0-5): ");

        int row = Integer.parseInt(scanner.nextLine());

        System.out.print("Column (0-5): ");
        int column = Integer.parseInt(scanner.nextLine());

        GameCommand command = new GameCommand(type, gameId, client.getClientId());
        command.put("row", row);
        command.put("column", column);
        send(command);
    }

    private void send(GameCommand command) {
        Map<String, Object> params = new HashMap<>();
        params.put("command", command);
        client.publish(commandTopic, params);
    }

    private void sleep(long milliseconds) {

        try {
            Thread.sleep(milliseconds);
        }

        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    private void showStartingRollMenu() {

        new Thread(() -> {

            System.out.println();

            System.out.println(
                    "YOUR STARTING ROLL"
            );

            System.out.println(
                    "1 - Roll dice"
            );

            System.out.print(
                    "Choice: "
            );


            String option =
                    scanner.nextLine();


            if (!option.equals("1")) {

                System.out.println(
                        "Invalid option."
                );

                showStartingRollMenu();

                return;
            }


            GameCommand command =
                    new GameCommand(
                            GameCommandType.START_ROLL_REQUEST,
                            gameId,
                            client.getClientId()
                    );


            send(command);

        }).start();
    }

    public static void main(String[] args) throws InterruptedException {
        new ConsoleSequenceDiceClient().start();
    }
}
