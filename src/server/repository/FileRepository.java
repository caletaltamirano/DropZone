package server.repository;

import common.model.Archivo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for {@link Archivo} entities.
 */
public class FileRepository implements Repository<Archivo> {

    private final Map<String, Archivo> store;

    public FileRepository() {
        this.store = new HashMap<>();
    }

    @Override
    public void save(Archivo file) {
        if (file == null || file.getId() == null) {
            throw new IllegalArgumentException("File and ID must not be null");
        }
        store.put(file.getId(), file);
    }

    @Override
    public Optional<Archivo> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Archivo> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void update(Archivo file) {
        if (!store.containsKey(file.getId())) {
            throw new IllegalArgumentException("File not found: " + file.getId());
        }
        store.put(file.getId(), file);
    }

    @Override
    public void delete(String id) {
        store.remove(id);
    }

    @Override
    public boolean exists(String id) {
        return store.containsKey(id);
    }

    /**
     * Returns all files owned by a specific user.
     */
    public List<Archivo> findByOwner(String ownerId) {
        List<Archivo> result = new ArrayList<>();
        for (Archivo file : store.values()) {
            if (file.getOwnerId().equals(ownerId)) {
                result.add(file);
            }
        }
        return result;
    }

    /**
     * Finds a file by its name (case-insensitive).
     */
    public Optional<Archivo> findByName(String name) {
        return store.values().stream()
                .filter(f -> f.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Returns all files belonging to a specific room.
     */
    public List<Archivo> findByRoom(String roomId) {
        List<Archivo> result = new ArrayList<>();
        for (Archivo file : store.values()) {
            if (roomId.equals(file.getRoomId())) {
                result.add(file);
            }
        }
        return result;
    }
}
