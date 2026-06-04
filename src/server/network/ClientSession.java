package server.network;

import common.model.Usuario;

/**
 * Holds the session state for a single connected client: the logged-in user and
 * the current room.
 */
public class ClientSession {

    private Usuario user;
    private String currentRoomId;

    public ClientSession() {
        this.user = null;
        this.currentRoomId = null;
    }

    /**
     * Returns true if a user has logged in.
     */
    public boolean isAuthenticated() {
        return user != null;
    }

    public Usuario getUser() {
        return user;
    }

    public String getCurrentRoomId() {
        return currentRoomId;
    }

    public void setUser(Usuario user) {
        this.user = user;
    }

    public void setCurrentRoomId(String roomId) {
        this.currentRoomId = roomId;
    }

    /**
     * Returns the user ID, or "anonymous" if not logged in.
     */
    public String getUserId() {
        return user != null ? user.getId() : "anonymous";
    }
}
