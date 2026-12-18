package SharedByClientAndServer;

import java.io.Serializable;
import java.util.Map;

public class Message implements Serializable {
    private RequestType type;
    private int clientId;
    private Object publisher;
    private String topic;
    private Map<String, Object> params;

    public Message(RequestType type, String topic, Map<String, Object> params){
        this.type = type;
        this.topic = topic;
        this.params = params;
    }

    public RequestType getType(){
        return type;
    }

    public int getClientId(){
        return clientId;
    }

    public void setClientId(int clientId){
        this.clientId = clientId;
    }

    public Object getPublisher(){
        return publisher;
    }

    public void setPublisher(Object publisher) {
        this.publisher = publisher;
    }

    public String getTopic(){
        return topic;
    }

    public Map<String, Object> getParams(){
        return params;
    }
}
