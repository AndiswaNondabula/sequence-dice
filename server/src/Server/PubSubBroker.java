package Server;

import SharedByClientAndServer.Subscriber;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PubSubBroker {
    private Map<String, Set<Subscriber>> subscribers;

    static private final PubSubBroker instance = new PubSubBroker();

    private PubSubBroker() {
        subscribers = new ConcurrentHashMap<>();
    }

    static public PubSubBroker getInstance() {
        return instance;
    }

    public void subscribe(String topic, Subscriber subscriber) {
        Set<Subscriber> subscriberSet;
        subscriberSet = subscribers.computeIfAbsent(topic, key -> ConcurrentHashMap.newKeySet());
        subscriberSet.add(subscriber);
    }

    public void unsubscribe(String topic, Subscriber subscriber) {
        Set<Subscriber> subscriberSet;
        subscriberSet = subscribers.get(topic);

        if(subscriberSet == null)
            return;

        subscriberSet.remove(subscriber);

        if(subscriberSet.isEmpty())
            subscribers.remove(topic, subscriberSet);
    }

    public void unsubscribe(Subscriber subscriber) {
        List<String> topics = new ArrayList<>(subscribers.keySet());

        for (String topic : topics) {
            unsubscribe(topic, subscriber);
        }
    }

    public void publish(Object publisher, String topic, Map<String, Object> params) {
        Set<Subscriber> subscriberSet = subscriberSet = subscribers.get(topic);

        if(subscriberSet == null)
            return;

        subscriberSet.forEach(subscriber -> subscriber.onPublished(publisher, topic, params));
    }
}