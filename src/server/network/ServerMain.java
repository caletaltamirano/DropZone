package server.network;

import common.util.Protocol;

/**
 * Entry point for the DropZone server.
 */
public class ServerMain {

    public static void main(String[] args) {
        int port = Protocol.PORT;

        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Puerto inválido, usando el puerto por defecto: "
                    + Protocol.PORT);
            }
        }

        DropZoneServer.getInstance().start(port);
    }
}