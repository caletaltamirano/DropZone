package server.service;

import common.model.Usuario;
import common.util.Response;
import server.repository.RepositoryManager;
import server.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;

/**
 * Handles user authentication and registration. Validates credentials against
 * the {@link UserRepository}.
 */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this.userRepository = RepositoryManager.getInstance().getUserRepository();
        preloadUsers();
    }

    /**
     * Preloads a few test users if the repository is empty.
     */
    private void preloadUsers() {
        if (userRepository.findAll().isEmpty()) {
            userRepository.save(new Usuario("admin", "admin", "admin123",
                    Usuario.Role.ADMIN));
            userRepository.save(new Usuario("user1", "carlos", "1234",
                    Usuario.Role.USER));
            userRepository.save(new Usuario("user2", "maria", "abcd",
                    Usuario.Role.USER));
            System.out.println("[AuthService] Usuarios de prueba precargados.");
        }
    }

    /**
     * Validates a login attempt.
     *
     * @param name the user name
     * @param password the password
     * @return response with the authenticated user on success
     */
    public Response<Usuario> login(String name, String password) {
        Optional<Usuario> opt = userRepository.findByName(name);

        if (!opt.isPresent()) {
            return Response.error("Usuario no encontrado: " + name);
        }

        Usuario user = opt.get();
        if (!user.getPassword().equals(password)) {
            return Response.error("Contraseña incorrecta.");
        }

        return Response.ok("Login exitoso", user);
    }

    /**
     * Registers a new user.
     *
     * @param name the desired user name
     * @param password the password
     * @return response with the created user on success
     */
    public Response<Usuario> register(String name, String password) {
        if (userRepository.findByName(name).isPresent()) {
            return Response.error("El usuario ya existe: " + name);
        }

        String id = UUID.randomUUID().toString();
        Usuario user = new Usuario(id, name, password, Usuario.Role.USER);
        userRepository.save(user);

        return Response.ok("Usuario registrado correctamente", user);
    }
}
