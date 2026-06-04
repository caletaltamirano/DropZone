package server.network;

import common.util.Protocol;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory that produces the correct {@link CommandHandler} for a given protocol
 * command. Singleton.
 *
 * Adding a new command only requires registering it here, without modifying
 * ClientHandler (Open/Closed Principle).
 */
public class CommandFactory {

    private static CommandFactory instance;

    /**
     * Maps command names to their handler instances.
     */
    private final Map<String, CommandHandler> handlers;

    private CommandFactory() {
        this.handlers = new HashMap<>();
        registerCommands();
    }

    public static CommandFactory getInstance() {
        if (instance == null) {
            synchronized (CommandFactory.class) {
                if (instance == null) {
                    instance = new CommandFactory();
                }
            }
        }
        return instance;
    }

    /**
     * Registers all available command handlers.
     */
    private void registerCommands() {
        handlers.put(Protocol.LOGIN, new LoginCommand());
        handlers.put(Protocol.CREATE_ROOM, new CreateRoomCommand());
        handlers.put(Protocol.JOIN_ROOM, new JoinRoomCommand());
        handlers.put(Protocol.LIST_FILES, new ListFilesCommand());
        handlers.put(Protocol.UPLOAD_FILE, new UploadCommand());
        handlers.put(Protocol.DOWNLOAD_FILE, new DownloadCommand());
        handlers.put(Protocol.LOGOUT, new LogoutCommand());
        handlers.put(Protocol.REGISTER, new RegisterCommand());
        handlers.put(Protocol.LIST_ALL_FILES, new ListAllFilesCommand());
        handlers.put(Protocol.CHAT, new ChatCommand());
        handlers.put(Protocol.LIST_USERS, new ListUsersCommand());
    }

    /**
     * Returns the handler for a given command, or null if unknown.
     *
     * @param command the command name
     * @return the matching {@link CommandHandler}, or null
     */
    public CommandHandler getHandler(String command) {
        return handlers.get(command);
    }
}
