package server.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Central notification hub implementing the Subject role of the Observer
 * pattern. Singleton. Broadcasts server events to all subscribed observers.
 */
public class NotificationCenter implements Subject {

    private static NotificationCenter instance;

    /**
     * Thread-safe list of subscribed observers.
     */
    private final List<Observer> observers;

    private NotificationCenter() {
        this.observers = Collections.synchronizedList(new ArrayList<>());
    }

    public static NotificationCenter getInstance() {
        if (instance == null) {
            synchronized (NotificationCenter.class) {
                if (instance == null) {
                    instance = new NotificationCenter();
                }
            }
        }
        return instance;
    }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String event) {
        synchronized (observers) {
            for (Observer observer : observers) {
                observer.update(event);
            }
        }
        System.out.println("[NotificationCenter] Evento difundido: " + event
                + " | Observadores: " + observers.size());
    }
}
