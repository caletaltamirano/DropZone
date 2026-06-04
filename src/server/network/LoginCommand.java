package server.network;

import common.model.Usuario;
import common.util.Protocol;
import common.util.Response;

/**
 * Handles the LOGIN command. Expected format: LOGIN|name|password
 */
public class LoginCommand implements CommandHandler {

    @Override
    public void handle(String[] parts, ClientHandler context) {
        if (parts.length < 3) {
            context.sendMessage(Protocol.ERROR + Protocol.SEP
                    + "Formato: LOGIN|nombre|contrasena");
            return;
        }

        String name = parts[1];
        String password = parts[2];

        Response<Usuario> result = context.getAuthService().login(name, password);

        if (result.isSuccess()) {
            context.getSession().setUser(result.getData());
            context.sendMessage(Protocol.OK + Protocol.SEP
                    + "Bienvenido, " + result.getData().getName()
                    + " (" + result.getData().getRole() + ")");
        } else {
            context.sendMessage(Protocol.ERROR + Protocol.SEP + result.getMessage());
        }
    }
}
