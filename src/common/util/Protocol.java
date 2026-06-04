package common.util;

/**
 * Defines all protocol constants shared between server and client.
 */
public final class Protocol {

    // Client-to-server commands
    public static final String LOGIN = "LOGIN";
    public static final String CREATE_ROOM = "CREATE_ROOM";
    public static final String JOIN_ROOM = "JOIN_ROOM";
    public static final String UPLOAD_FILE = "UPLOAD_FILE";
    public static final String DOWNLOAD_FILE = "DOWNLOAD_FILE";
    public static final String LIST_FILES = "LIST_FILES";
    public static final String LOGOUT = "LOGOUT";
    public static final String REGISTER = "REGISTER";
    public static final String LIST_ALL_FILES = "LIST_ALL_FILES";
    public static final String CHAT = "CHAT";
    public static final String LIST_USERS = "LIST_USERS";
    public static final String USER_LIST = "USER_LIST";
    public static final String CHAT_MSG = "CHAT_MSG";

    // Server responses
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";
    public static final String READY = "READY";
    public static final String NOTIFICATION = "NOTIFICATION";
    public static final String RESPONSE = "RESPONSE";

    /**
     * Field separator used in text-based messages.
     */
    public static final String SEP = "|";

    /**
     * Default server port.
     */
    public static final int PORT = 5000;

    private Protocol() {
    }
}
