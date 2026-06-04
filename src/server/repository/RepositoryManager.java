package server.repository;

/**
 * Singleton that centralizes access to all repositories. Uses double-checked
 * locking for thread safety.
 */
public class RepositoryManager {

    private static RepositoryManager instance;

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final FileRepository fileRepository;

    private RepositoryManager() {
        this.userRepository = new UserRepository();
        this.roomRepository = new RoomRepository();
        this.fileRepository = new FileRepository();
    }

    public static RepositoryManager getInstance() {
        if (instance == null) {
            synchronized (RepositoryManager.class) {
                if (instance == null) {
                    instance = new RepositoryManager();
                }
            }
        }
        return instance;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public RoomRepository getRoomRepository() {
        return roomRepository;
    }

    public FileRepository getFileRepository() {
        return fileRepository;
    }
}
