package client.gui;

import client.network.ClientConnection;
import common.util.Protocol;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;


/**
 * Entry point for the DropZone graphical client.
 */
public class GuiClientMain {

    public static void main(String[] args) {
        applyDarkDialogs();

        SwingUtilities.invokeLater(() -> {
            // Ask for the server IP (defaults to localhost)
            String host = JOptionPane.showInputDialog(null,
                    "Dirección IP del servidor:",
                    "Conexión a DropZone",
                    JOptionPane.QUESTION_MESSAGE);

            if (host == null || host.trim().isEmpty()) {
                host = "localhost";
            }
            host = host.trim();

            ClientConnection connection
                    = new ClientConnection(host, Protocol.PORT);

            if (connection.connect()) {
                DropZoneGUI gui = new DropZoneGUI(connection);
                gui.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar al servidor en " + host + ".\n"
                        + "Verifique la IP y que el servidor esté corriendo.",
                        "Error de conexión",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    /**
     * Applies dark colors to dialogs and inputs.
     */
    private static void applyDarkDialogs() {
        UIManager.put("OptionPane.background", UITheme.BG_PANEL);
        UIManager.put("Panel.background", UITheme.BG_PANEL);
        UIManager.put("OptionPane.messageForeground", UITheme.TEXT_PRIMARY);
        UIManager.put("TextField.background", UITheme.BG_ELEVATED);
        UIManager.put("TextField.foreground", UITheme.TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", UITheme.TEXT_PRIMARY);
        UIManager.put("PasswordField.background", UITheme.BG_ELEVATED);
        UIManager.put("PasswordField.foreground", UITheme.TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", UITheme.TEXT_PRIMARY);
        UIManager.put("Button.background", UITheme.BG_ELEVATED);
        UIManager.put("Button.foreground", UITheme.TEXT_PRIMARY);
    }
}
