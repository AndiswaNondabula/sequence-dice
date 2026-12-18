package Client;

import SharedByClientAndServer.Subscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ClientMain {

    public static void main(String[] args) {

        BrokerClient client = new BrokerClient();
        client.connect("localhost", 5050);

        Subscriber subscriber =
                (publisher, topic, params) -> {
                    System.out.println("\nPublication received!");
                    System.out.println("Publisher: " + publisher);
                    System.out.println("Topic: " + topic);
                    System.out.println("Parameters: " + params);
                };

        client.subscribe("hello", subscriber);


        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running && client.isConnected()) {

            System.out.println();
            System.out.println("----- PUB/SUB CLIENT -----");
            System.out.println("1. Publish");
            System.out.println("2. Unsubscribe");
            System.out.println("3. Subscribe");
            System.out.println("4. Disconnect");

            System.out.print("Choice: ");

            String choice = scanner.nextLine();


            switch (choice) {

                case "1":
                    Map<String, Object> params = new HashMap<>();
                    System.out.print("Enter message: ");
                    String text = scanner.nextLine();
                    params.put("message", text);
                    client.publish("hello", params);
                    break;


                case "2":
                    client.unsubscribe("hello", subscriber);
                    System.out.println("Unsubscribed from hello.");
                    break;


                case "3":
                    client.subscribe("hello", subscriber);
                    System.out.println("Subscribed to hello.");
                    break;

                case "4":
                    running = false;
                    client.disconnect();
                    System.out.println("Disconnected from server.");
                    break;

                default:
                    System.out.println("Invalid option.");
                    break;
            }
        }
        scanner.close();
        System.out.println("Client closed.");
    }
}