package server.repository;

import common.model.Sala;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for {@link Sala} entities.
 */
public class RoomRepository implements Repository<Sala> {

    private final Map<String, Sala> store;

    public RoomRepository() {
        this.store = new HashMap<>();
    }

    @Override
    public void save(Sala room) {
        if (room == null || room.getId() == null) {
            throw new IllegalArgumentException("Room and ID must not be null");
        }
        store.put(room.getId(), room);
    }

    @Override
    public Optional<Sala> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Sala> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void update(Sala room) {
        if (!store.containsKey(room.getId())) {
            throw new IllegalArgumentException("Room not found: " + room.getId());
        }
        store.put(room.getId(), room);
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
     * Finds a room by its name (case-insensitive).
     */
    public Optional<Sala> findByName(String name) {
        return store.values().stream()
                .filter(r -> r.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Returns all rooms that contain a specific user.
     */
    public List<Sala> findByUser(String userId) {
        List<Sala> result = new ArrayList<>();
        for (Sala room : store.values()) {
            if (room.getUserIds().contains(userId)) {
                result.add(room);
            }
        }
        return result;
    }
}
