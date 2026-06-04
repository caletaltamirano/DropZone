package server.service;

import common.model.Sala;
import common.util.Response;
import server.repository.RepositoryManager;
import server.repository.RoomRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles room creation, joining and listing.
 */
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService() {
        this.roomRepository = RepositoryManager.getInstance().getRoomRepository();
        preloadRooms();
    }

    /**
     * Preloads a default general room if none exist.
     */
    private void preloadRooms() {
        if (roomRepository.findAll().isEmpty()) {
            roomRepository.save(new Sala("general", "General"));
            System.out.println("[RoomService] Sala 'General' precargada.");
        }
    }

    /**
     * Creates a new room.
     *
     * @param name the room name
     * @return response with the created room
     */
    public Response<Sala> createRoom(String name) {
        if (roomRepository.findByName(name).isPresent()) {
            return Response.error("Ya existe una sala con ese nombre: " + name);
        }

        String id = UUID.randomUUID().toString();
        Sala room = new Sala(id, name);
        roomRepository.save(room);

        return Response.ok("Sala creada", room);
    }

    /**
     * Adds a user to a room.
     *
     * @param roomId the room ID
     * @param userId the user ID
     * @return response with the joined room
     */
    public Response<Sala> joinRoom(String roomId, String userId) {
        Optional<Sala> opt = roomRepository.findById(roomId);

        if (!opt.isPresent()) {
            // Try by name as a fallback
            opt = roomRepository.findByName(roomId);
        }

        if (!opt.isPresent()) {
            return Response.error("Sala no encontrada: " + roomId);
        }

        Sala room = opt.get();
        room.addUser(userId);
        roomRepository.update(room);

        return Response.ok("Unido a la sala", room);
    }

    /**
     * Returns all rooms in the system.
     */
    public Response<List<Sala>> listRooms() {
        List<Sala> rooms = roomRepository.findAll();
        return Response.ok("Salas: " + rooms.size(), rooms);
    }
}
