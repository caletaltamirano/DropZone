package server.network;

import common.util.Protocol;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central notification hub implementing the Subject role of the Observer
 * pattern. Singleton. Broadcasts server events and chat messages to all
 * subscribed observers, and keeps track of the currently connected users.
 */
public class NotificationCenter implements Subject {

    private static NotificationCenter instance;

    private final List<Observer> observers;

    /**
     * Set of currently connected user names (thread-safe).
     */
    private final Set<String> connectedUsers;

    private NotificationCenter() {
        this.observers = Collections.synchronizedList(new ArrayList<>());
        this.connectedUsers = ConcurrentHashMap.newKeySet();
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
        broadcast(Protocol.NOTIFICATION + Protocol.SEP + event);
        System.out.println("[NotificationCenter] Evento: " + event
                + " | Observadores: " + observers.size());
    }

    /**
     * Broadcasts a raw message (already formatted with its prefix) to every
     * connected observer.
     *
     * @param rawMessage the full message including its protocol prefix
     */
    public void broadcast(String rawMessage) {
        synchronized (observers) {
            for (Observer observer : observers) {
                observer.update(rawMessage);
            }
        }
    }

    /**
     * Sends a chat message to all connected clients.
     *
     * @param sender the user name of the sender
     * @param text the message content
     */
    public void broadcastChat(String sender, String text) {
        broadcast(Protocol.CHAT_MSG + Protocol.SEP + sender + Protocol.SEP + text);
        System.out.println("[Chat] " + sender + ": " + text);
    }

    /**
     * Registers a user as connected and notifies everyone.
     */
    public void userConnected(String userName) {
        connectedUsers.add(userName);
        broadcastUserList();
    }

    /**
     * Removes a user from the connected set and notifies everyone.
     */
    public void userDisconnected(String userName) {
        connectedUsers.remove(userName);
        broadcastUserList();
    }

    /**
     * Sends the current connected-user list to all clients.
     */
    public void broadcastUserList() {
        StringBuilder sb = new StringBuilder();
        for (String user : connectedUsers) {
            sb.append(user).append(",");
        }
        broadcast(Protocol.USER_LIST + Protocol.SEP + sb.toString());
    }
}
