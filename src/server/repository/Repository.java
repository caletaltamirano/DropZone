package server.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic repository interface defining standard CRUD operations.
 *
 * @param <T> the entity type managed by this repository
 */
public interface Repository<T> {

    void save(T entity);

    Optional<T> findById(String id);

    List<T> findAll();

    void update(T entity);

    void delete(String id);

    boolean exists(String id);
}
