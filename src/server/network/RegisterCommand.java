package server.network;

import common.model.Usuario;
import common.util.Protocol;
import common.util.Response;

/**
 * Handles the REGISTER command. Expected format: REGISTER|name|password
 */
public class RegisterCommand implements CommandHandler {
    

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (parts.length < 3) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Formato: REGISTER|nombre|contrasena");
            return;
        }

        String name = parts[1];
        String password = parts[2];

        Response<Usuario> result = context.getAuthService().register(name, password);

        if (result.isSuccess()) {
            context.sendMessage(Protocol.OK + Protocol.SEP
                    + "Usuario registrado: " + name + ". Ahora puede iniciar sesión.");
        } else {
            context.sendMessage(Protocol.ERROR + Protocol.SEP + result.getMessage());
        }
    }
}
