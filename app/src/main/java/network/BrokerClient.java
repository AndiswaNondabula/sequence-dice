package network;

import SharedByClientAndServer.Message;
import SharedByClientAndServer.RequestType;
import SharedByClientAndServer.Subscriber;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BrokerClient {
    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;

    private int clientId;

    private boolean connected;

    private Thread listenerThread;

    private Map<String, Set<Subscriber>> subscribers;

    private final ExecutorService senderExecutor;

    public BrokerClient(){
        subscribers = new ConcurrentHashMap<>();
        senderExecutor = Executors.newSingleThreadExecutor();
    }

    public void connect(String serverAddress, int port){
        try{
            socket = new Socket(serverAddress, port);
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();

            input = new ObjectInputStream(socket.getInputStream());

            connected = true;

            listenerThread = new Thread(this::listen, "BrokerClient-Listener");
            listenerThread.start();
        }catch (IOException e){
            System.out.println("Could not connect to sever: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void subscribe(String topic, Subscriber subscriber){
        Set<Subscriber> subscriberSet = subscribers.computeIfAbsent(topic, key-> ConcurrentHashMap.newKeySet());
        boolean firstSubscriber = subscriberSet.isEmpty();
        subscriberSet.add(subscriber);

        if(firstSubscriber){
            Message message = new Message(RequestType.SUBSCRIBE, topic, null);
            send(message);
        }
    }

    public void unsubscribe(String topic, Subscriber subscriber){
        Set<Subscriber> subscriberSet = subscribers.get(topic);

        if(subscriberSet == null)
            return;

        subscriberSet.remove(subscriber);

        if(subscriberSet.isEmpty()){
            subscribers.remove(topic, subscriberSet);
            Message message = new Message(RequestType.UNSUBSCRIBE, topic, null);
            send(message);
        }
    }

    public void unsubscribe(Subscriber subscriber){
        List<String> topics = new ArrayList<>(subscribers.keySet());

        for (String topic : topics) {
            unsubscribe(topic, subscriber);
        }
    }

    public void publish(String topic, Map<String, Object> params){
        Message message = new Message(RequestType.PUBLISH, topic, params);
        send(message);
    }

    private void listen(){
        try{
            while(connected){
                Message message = (Message) input.readObject();
                processMessage(message);
            }
        }catch(IOException e){
            System.out.println("Connection to server lost: " + e.getMessage());
        }catch(ClassNotFoundException e){
            System.out.println("Unknown message received");
        }finally{
            connected = false;
        }
    }

    private void processMessage(Message message) {
        switch(message.getType()){
            case CONNECTED:
                clientId = message.getClientId();
                System.out.println("Connected to broker. CLient ID: " + clientId);
                break;

            case PUBLICATION:
                notifySubscribers(message.getPublisher(), message.getTopic(), message.getParams());
                break;

            default:
                System.out.println("Unknown message from server: " + message.getType());
                break;
        }
    }

    private void notifySubscribers(Object publisher, String topic, Map<String, Object> params){
        Set<Subscriber> subscriberSet =subscribers.get(topic);
        if(subscriberSet == null){
            return;
        }

        subscriberSet.forEach(subscriber ->{
            subscriber.onPublished(publisher, topic, params);
        });
    }

    private void send(Message message){
        if(!connected || output == null){
            System.out.println("The client is not connected.");
            return;
        }
        senderExecutor.execute(()->{
            if(!connected || output == null){
                return;
            }

            try{
                output.writeObject(message);
                output.flush();
            } catch (IOException e) {
                System.out.println("Failed to send message: " + e.getMessage());
            }
        });

    }

    public void disconnect(){

        if(!connected) return;

        senderExecutor.execute(()->{

            try{
                if(connected && output != null){
                    Message message = new Message(RequestType.DISCONNECT, null,null);
                    output.writeObject(message);
                    output.flush();
                }
            }catch (IOException e){
                System.out.println("Could not disconnect message.");
            }finally{
                connected = false;

                try{
                    if(input != null) input.close();
                    if(output!= null) output.close();
                    if(socket != null && !socket.isClosed()) socket.close();
                }catch (IOException e){
                    System.out.println("Error closing connection for client " + clientId);
                }
                senderExecutor.shutdown();
            }

        });

    }

    public int getClientId(){
        return clientId;
    }

    public boolean isConnected(){
        return connected;
    }

}
