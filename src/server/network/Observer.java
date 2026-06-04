package server.network;

/**
 * Observer interface for the notification system. Any object that wants to
 * receive server events implements this.
 */
public interface Observer {

    /**
     * Called when an event occurs that this observer is subscribed to.
     *
     * @param event the notification message
     */
    void update(String event);
}
