package common.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a room where users can share files.
 */
public class Sala implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private Set<String> userIds;
    private List<Archivo> files;

    public Sala(String id, String name) {
        this.id = id;
        this.name = name;
        this.userIds = new HashSet<>();
        this.files = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<String> getUserIds() {
        return userIds;
    }

    public List<Archivo> getFiles() {
        return files;
    }

    /**
     * Adds a user ID to this room.
     */
    public void addUser(String userId) {
        userIds.add(userId);
    }

    /**
     * Removes a user ID from this room.
     */
    public void removeUser(String userId) {
        userIds.remove(userId);
    }

    /**
     * Adds a file to this room.
     */
    public void addFile(Archivo file) {
        files.add(file);
    }

    @Override
    public String toString() {
        return "Sala{id='" + id + "', name='" + name
                + "', users=" + userIds.size()
                + ", files=" + files.size() + "}";
    }
}
