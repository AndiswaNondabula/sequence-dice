package Server;

import SharedByClientAndServer.Message;
import SharedByClientAndServer.RequestType;
import SharedByClientAndServer.Subscriber;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Map;


public class ClientHandler implements Runnable, Subscriber {
    private int clientId;
    private Socket socket;
    private PubSubBroker broker;

    private ObjectInputStream ois;
    private ObjectOutputStream oos;
    private String serverAddress;
    private boolean running;

    public ClientHandler(int clientId, Socket socket, PubSubBroker broker){
        this.clientId = clientId;
        this.socket = socket;
        this.broker = broker;
    }

    @Override
    public void run(){
        try {
            oos = new ObjectOutputStream(socket.getOutputStream());
            oos.flush();

            ois = new ObjectInputStream(socket.getInputStream());

            running = true;
            Message connectedMessage = new Message(RequestType.CONNECTED, null, null);
            connectedMessage.setClientId(clientId);
            send(connectedMessage);

            while(running){
                Message request = (Message) ois.readObject();
                processRequest(request);
            }



        } catch (IOException e) {
            System.out.println("Client " + clientId + " disconnected.");
        } catch (ClassNotFoundException e) {
            System.out.println("Unkown message received from client " + clientId);
        }finally{
            disconnect();
        }
    }

    private void processRequest(Message request) throws IOException {
        switch(request.getType()){
            case SUBSCRIBE:
                broker.subscribe(request.getTopic(), this);
                break;
            case UNSUBSCRIBE:
                broker.unsubscribe(request.getTopic(), this);
                break;
            case PUBLISH:
                broker.publish(clientId, request.getTopic(), request.getParams());
                break;
            case DISCONNECT:
                disconnect();
                break;
            default:
                System.out.println("Unknown request from client " + clientId);
                break;


        }
    }

    private synchronized void send(Message message){
        try{
            oos.writeObject(message);
            oos.flush();
        }catch (IOException e){
            System.out.println("Failed to send message to client " + clientId);
        }
    }

    private void disconnect(){
        running = false;
        broker.unsubscribe(this);

        try{
            if(ois != null) ois.close();
            if(oos!= null) oos.close();
            if(socket != null && !socket.isClosed()) socket.close();
        }catch (IOException e){
            System.out.println("Error closing connection for client " + clientId);
        }

    }

    @Override
    public void onPublished(Object publisher, String topic, Map<String, Object> params){
        Message msg = new Message(RequestType.PUBLICATION, topic, params);
        msg.setPublisher(publisher);
        send(msg);
    }

    public int getClientId(){
        return clientId;
    }

}
