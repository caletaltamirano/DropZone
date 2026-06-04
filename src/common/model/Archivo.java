package common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a file stored in the system.
 */
public class Archivo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private long size;
    private String ownerId;
    private String roomId;
    private LocalDateTime uploadDate;
    private String checksum;
    private String path;

    public Archivo(String id, String name, long size,
            String ownerId, String roomId, String path) {
        this.id = id;
        this.name = name;
        this.size = size;
        this.ownerId = ownerId;
        this.roomId = roomId;
        this.path = path;
        this.uploadDate = LocalDateTime.now();
        this.checksum = "";
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getSize() {
        return size;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getRoomId() {
        return roomId;
    }

    public LocalDateTime getUploadDate() {
        return uploadDate;
    }

    public String getChecksum() {
        return checksum;
    }

    public String getPath() {
        return path;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return "Archivo{id='" + id + "', name='" + name
                + "', size=" + size + " bytes, ownerId='" + ownerId
                + "', roomId='" + roomId + "'}";
    }
}
