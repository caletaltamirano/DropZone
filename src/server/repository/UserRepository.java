package server.repository;

import common.model.Usuario;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory repository for {@link Usuario} entities.
 */
public class UserRepository implements Repository<Usuario> {

    private final Map<String, Usuario> store;

    public UserRepository() {
        this.store = new HashMap<>();
    }

    @Override
    public void save(Usuario user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("User and ID must not be null");
        }
        store.put(user.getId(), user);
    }

    @Override
    public Optional<Usuario> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Usuario> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void update(Usuario user) {
        if (!store.containsKey(user.getId())) {
            throw new IllegalArgumentException("User not found: " + user.getId());
        }
        store.put(user.getId(), user);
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
     * Finds a user by their name (case-insensitive).
     */
    public Optional<Usuario> findByName(String name) {
        return store.values().stream()
                .filter(u -> u.getName().equalsIgnoreCase(name))
                .findFirst();
    }
}
