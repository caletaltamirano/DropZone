package server.network;

/**
 * Subject interface for the Observer pattern. Manages a list of observers and
 * notifies them of events.
 */
public interface Subject {

    /**
     * Registers an observer to receive notifications.
     */
    void addObserver(Observer observer);

    /**
     * Removes an observer so it no longer receives notifications.
     */
    void removeObserver(Observer observer);

    /**
     * Notifies all registered observers of an event.
     *
     * @param event the message to broadcast
     */
    void notifyObservers(String event);
}
