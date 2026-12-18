package Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BrokerServer extends Thread {
    private ServerSocket server;
    private PubSubBroker broker;

    private AtomicInteger nextClient;

    public int port;

    private Map<Integer, ClientHandler> clients;

    private boolean running;

    public BrokerServer(int port, PubSubBroker broker){
        this.port = port;
        this.broker = broker;
        nextClient = new AtomicInteger(1);
        clients = new ConcurrentHashMap<>();
    }

    @Override
    public void run(){
        try{
            server = new ServerSocket(port);
            running = true;
            System.out.println("Broker Server started on port: " + port);
            acceptClients();
        }catch (IOException e){
            if(running){
                System.out.println("Server error: " + e.getMessage());
            }
        }
    }

    private void acceptClients(){
        while(running){
            try{
                Socket clientSocket = server.accept();

                int clientId = nextClient.getAndIncrement();

                System.out.println("Client connected ID: " +  clientId);

                ClientHandler clientHandler = new ClientHandler(clientId, clientSocket, broker);
                clients.put(clientId, clientHandler);

                Thread clientThread = new Thread(clientHandler);
                clientThread.start();
            }catch(IOException e){
                if(running){
                    System.out.println("Error accepting client: " + e.getMessage());
                }
            }
        }
    }

    public void stopServer(){
        running = false;
        try{
            if(server != null && !server.isClosed()){
                server.close();
            }
        }catch(IOException e){
            if(running){
                System.out.println("Error accepting client: " + e.getMessage());
            }
        }
    }

}
