package client.gui;

import client.network.ClientConnection;
import common.util.ChecksumUtil;
import common.util.FileTransferUtil;
import common.util.Protocol;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Main graphical interface for the DropZone client. Dark, minimalist theme with
 * a purple accent.
 */
public class DropZoneGUI extends JFrame {

    private static final String DOWNLOAD_DIR = "dropzone_downloads";

    private final ClientConnection connection;

    private JLabel statusLabel;
    private JLabel userLabel;
    private JLabel roomLabel;
    private JTextArea chatArea;
    private JTextField chatInput;
    private DefaultListModel<String> userListModel;
    private JList<String> userList;

    private DefaultTableModel tableModel;
    private JTable fileTable;
    private JTextArea logArea;

    /**
     * True while a command is waiting for its direct response.
     */
    private volatile boolean awaitingResponse = false;

    public DropZoneGUI(ClientConnection connection) {
        this.connection = connection;
        createDownloadDirectory();
        buildUI();
        startNotificationListener();
    }

    private void createDownloadDirectory() {
        File dir = new File(DOWNLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void buildUI() {
        setTitle("DropZone");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildChatPanel(), BorderLayout.EAST);
        root.add(buildLogPanel(), BorderLayout.SOUTH);

        setContentPane(root);

        String welcome = connection.receiveResponse();
        if (welcome != null) {
            log("[Servidor] " + welcome);
        }
    }

    /**
     * Header: app title and the three state chips.
     */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        JLabel title = new JLabel("DropZone");
        title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));
        title.setForeground(UITheme.ACCENT);

        JPanel chips = new JPanel(new GridLayout(1, 3, 10, 0));
        chips.setBackground(UITheme.BG_DARK);
        chips.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        statusLabel = chip("● Conectado", UITheme.SUCCESS);
        userLabel = chip("Usuario: sin sesión", UITheme.TEXT_SECONDARY);
        roomLabel = chip("Sala: ninguna", UITheme.TEXT_SECONDARY);

        chips.add(wrapChip(statusLabel));
        chips.add(wrapChip(userLabel));
        chips.add(wrapChip(roomLabel));

        header.add(title, BorderLayout.NORTH);
        header.add(chips, BorderLayout.CENTER);
        return header;
    }

    private JLabel chip(String text, Color fg) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_BOLD);
        label.setForeground(fg);
        return label;
    }

    private JPanel wrapChip(JLabel label) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panel.setBackground(UITheme.BG_PANEL);
        panel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        panel.add(label);
        return panel;
    }

    /**
     * Center: action buttons + file table.
     */
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(UITheme.BG_DARK);

        // Two rows of buttons
        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setBackground(UITheme.BG_DARK);

        JPanel row1 = buttonRow();
        row1.add(UITheme.button("Login", true));
        row1.add(UITheme.button("Registrarse", false));
        row1.add(UITheme.button("Crear sala", false));
        row1.add(UITheme.button("Unirse a sala", false));

        JPanel row2 = buttonRow();
        row2.add(UITheme.button("Subir archivo", true));
        row2.add(UITheme.button("Descargar", false));
        row2.add(UITheme.button("Ver mi sala", false));
        row2.add(UITheme.button("Ver todos", false));

        // Wire actions by reading the button text
        wire(row1, 0, this::doLogin);
        wire(row1, 1, this::doRegister);
        wire(row1, 2, this::doCreateRoom);
        wire(row1, 3, this::doJoinRoom);
        wire(row2, 0, this::doUpload);
        wire(row2, 1, this::doDownload);
        wire(row2, 2, () -> doListFiles(Protocol.LIST_FILES));
        wire(row2, 3, () -> doListFiles(Protocol.LIST_ALL_FILES));

        actions.add(row1);
        actions.add(Box.createVerticalStrut(8));
        actions.add(row2);

        center.add(actions, BorderLayout.NORTH);
        center.add(buildTable(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buttonRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setBackground(UITheme.BG_DARK);
        return row;
    }

    /**
     * Attaches an action to the nth button in a row.
     */
    private void wire(JPanel row, int index, Runnable action) {
        ((JButton) row.getComponent(index))
                .addActionListener(e -> action.run());
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Tamaño"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        fileTable = new JTable(tableModel);
        fileTable.setBackground(UITheme.BG_PANEL);
        fileTable.setForeground(UITheme.TEXT_PRIMARY);
        fileTable.setGridColor(UITheme.BORDER);
        fileTable.setRowHeight(30);
        fileTable.setFont(UITheme.FONT_NORMAL);
        fileTable.setSelectionBackground(UITheme.ACCENT_DARK);
        fileTable.setSelectionForeground(Color.WHITE);
        fileTable.setShowVerticalLines(false);
        fileTable.setIntercellSpacing(new Dimension(0, 1));

        // Header styling
        JTableHeader th = fileTable.getTableHeader();
        th.setBackground(UITheme.BG_ELEVATED);
        th.setForeground(UITheme.TEXT_SECONDARY);
        th.setFont(UITheme.FONT_BOLD);
        th.setBorder(BorderFactory.createEmptyBorder());

        // Cell renderer for padding
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table,
                    Object value, boolean isSelected, boolean hasFocus,
                    int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(UITheme.BG_PANEL);
                    c.setForeground(UITheme.TEXT_PRIMARY);
                }
                return c;
            }
        };
        for (int i = 0; i < fileTable.getColumnCount(); i++) {
            fileTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane scroll = new JScrollPane(fileTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        scroll.getViewport().setBackground(UITheme.BG_PANEL);
        scroll.setPreferredSize(new Dimension(720, 240));
        return scroll;
    }

    private JScrollPane buildLogPanel() {
        logArea = new JTextArea(7, 60);
        logArea.setEditable(false);
        logArea.setFont(UITheme.FONT_MONO);
        logArea.setBackground(UITheme.BG_PANEL);
        logArea.setForeground(UITheme.TEXT_SECONDARY);
        logArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(14, 0, 0, 0),
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true)));
        scroll.getViewport().setBackground(UITheme.BG_PANEL);
        return scroll;
    }

    /**
     * Right-side panel: connected users and global chat.
     */
    private JPanel buildChatPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        panel.setPreferredSize(new Dimension(280, 0));

        // --- Connected users ---
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setBackground(UITheme.BG_PANEL);
        userList.setForeground(UITheme.TEXT_PRIMARY);
        userList.setFont(UITheme.FONT_NORMAL);
        userList.setFixedCellHeight(26);
        userList.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JScrollPane userScroll = new JScrollPane(userList);
        userScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        userScroll.getViewport().setBackground(UITheme.BG_PANEL);
        userScroll.setPreferredSize(new Dimension(280, 150));

        JPanel usersBox = new JPanel(new BorderLayout(0, 6));
        usersBox.setBackground(UITheme.BG_DARK);
        usersBox.add(sectionLabel("Conectados"), BorderLayout.NORTH);
        usersBox.add(userScroll, BorderLayout.CENTER);

        // --- Chat area ---
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(UITheme.FONT_NORMAL);
        chatArea.setBackground(UITheme.BG_PANEL);
        chatArea.setForeground(UITheme.TEXT_PRIMARY);
        chatArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        chatScroll.getViewport().setBackground(UITheme.BG_PANEL);

        // --- Chat input ---
        chatInput = new JTextField();
        chatInput.setFont(UITheme.FONT_NORMAL);
        chatInput.setBackground(UITheme.BG_ELEVATED);
        chatInput.setForeground(UITheme.TEXT_PRIMARY);
        chatInput.setCaretColor(UITheme.TEXT_PRIMARY);
        chatInput.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        chatInput.addActionListener(e -> sendChat());  // Enter sends

        JButton sendBtn = UITheme.button("Enviar", true);
        sendBtn.addActionListener(e -> sendChat());

        JPanel inputRow = new JPanel(new BorderLayout(6, 0));
        inputRow.setBackground(UITheme.BG_DARK);
        inputRow.add(chatInput, BorderLayout.CENTER);
        inputRow.add(sendBtn, BorderLayout.EAST);

        JPanel chatBox = new JPanel(new BorderLayout(0, 6));
        chatBox.setBackground(UITheme.BG_DARK);
        chatBox.add(sectionLabel("Chat global"), BorderLayout.NORTH);
        chatBox.add(chatScroll, BorderLayout.CENTER);
        chatBox.add(inputRow, BorderLayout.SOUTH);

        panel.add(usersBox, BorderLayout.NORTH);
        panel.add(chatBox, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Small section title used in the side panel.
     */
    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_BOLD);
        label.setForeground(UITheme.ACCENT);
        return label;
    }

    /**
     * Sends the text in the chat input to all connected users.
     */
    private void sendChat() {
        String text = chatInput.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        connection.sendCommand(Protocol.CHAT + Protocol.SEP + text);
        chatInput.setText("");
    }

    /**
     * Sends a command and waits for its direct response, pausing the async
     * listener so it does not steal the reply.
     *
     * @param command the full command string to send
     * @return the server response, or null on timeout
     */
    private String sendAndWait(String command) {
        awaitingResponse = true;
        try {
            connection.clearQueue();
            connection.sendCommand(command);
            return connection.receiveResponse();
        } finally {
            awaitingResponse = false;
        }
    }

    // ============ ACTIONS ============
    private void doLogin() {
        JTextField nameField = new JTextField();
        JPasswordField passField = new JPasswordField();
        Object[] message = {"Usuario:", nameField, "Contraseña:", passField};
        int option = JOptionPane.showConfirmDialog(this, message,
                "Iniciar sesión", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            String response = sendAndWait(
                    Protocol.LOGIN + Protocol.SEP + name + Protocol.SEP + pass);
            log("[Login] " + response);

            if (response != null && response.startsWith(Protocol.OK)) {
                userLabel.setText("Usuario: " + name);
                userLabel.setForeground(UITheme.TEXT_PRIMARY);
                // Just send; the async listener will pick up the USER_LIST broadcast
                connection.sendCommand(Protocol.LIST_USERS);
            }
        }
    }

    private void doRegister() {
        JTextField nameField = new JTextField();
        JPasswordField passField = new JPasswordField();
        Object[] message = {"Nuevo usuario:", nameField, "Contraseña:", passField};
        int option = JOptionPane.showConfirmDialog(this, message,
                "Registrarse", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            String response = sendAndWait(
                    Protocol.REGISTER + Protocol.SEP + name + Protocol.SEP + pass);
            log("[Registro] " + response);
        }
    }

    private void doCreateRoom() {
        String name = JOptionPane.showInputDialog(this, "Nombre de la sala:");
        if (name != null && !name.trim().isEmpty()) {
            String response = sendAndWait(
                    Protocol.CREATE_ROOM + Protocol.SEP + name.trim());
            log("[Crear sala] " + response);
            extractRoom(response);
        }
    }

    private void doJoinRoom() {
        String id = JOptionPane.showInputDialog(this,
                "ID o nombre de la sala (ej: general):");
        if (id != null && !id.trim().isEmpty()) {
            String response = sendAndWait(
                    Protocol.JOIN_ROOM + Protocol.SEP + id.trim());
            log("[Unirse] " + response);
            extractRoom(response);
        }
    }

    private void extractRoom(String response) {
        if (response != null && response.startsWith(Protocol.OK)) {
            int colonIdx = response.indexOf(": ");
            int pipeIdx = response.indexOf(" | ID:");
            if (colonIdx >= 0 && pipeIdx > colonIdx) {
                String roomName = response.substring(colonIdx + 2, pipeIdx);
                roomLabel.setText("Sala: " + roomName);
                roomLabel.setForeground(UITheme.ACCENT);
            }
        }
    }

    private void doUpload() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        String path = file.getAbsolutePath();

        // Pause the async listener for the whole transfer
        awaitingResponse = true;
        try {
            log("[Subida] Calculando checksum de " + file.getName() + "...");
            String checksum = ChecksumUtil.compute(path, ChecksumUtil.MD5);
            connection.clearQueue();
            connection.sendCommand(
                    Protocol.UPLOAD_FILE + Protocol.SEP + file.getName()
                    + Protocol.SEP + file.length() + Protocol.SEP + checksum);
            String response = connection.receiveResponse();

            if (response != null && response.startsWith(Protocol.READY)) {
                log("[Subida] Servidor listo. Transfiriendo...");
                FileTransferUtil.sendFile(path, connection.getTextWriter(), "upload");
                log("[Subida] " + connection.receiveResponse(30));
            } else {
                log("[Subida] " + response);
            }
        } catch (IOException e) {
            log("[Error] Subida fallida: " + e.getMessage());
        } finally {
            awaitingResponse = false;
        }
    }

    private void doDownload() {
        int selectedRow = fileTable.getSelectedRow();
        String fileId;
        if (selectedRow >= 0) {
            fileId = (String) tableModel.getValueAt(selectedRow, 0);
        } else {
            fileId = JOptionPane.showInputDialog(this,
                    "Seleccione un archivo de la tabla o ingrese su ID:");
            if (fileId == null || fileId.trim().isEmpty()) {
                return;
            }
        }

        // Pause the async listener for the whole transfer
        awaitingResponse = true;
        try {
            connection.clearQueue();
            connection.sendCommand(Protocol.DOWNLOAD_FILE + Protocol.SEP + fileId);
            String response = connection.receiveResponse();

            if (response == null || !response.startsWith(Protocol.READY)) {
                log("[Descarga] Respuesta inesperada: " + response);
                return;
            }

            String[] meta = response.split("\\" + Protocol.SEP);
            String fileName = meta[1];
            long fileSize = Long.parseLong(meta[2]);
            String checksum = meta[3];
            String destPath = DOWNLOAD_DIR + File.separator + fileName;

            log("[Descarga] Descargando " + fileName + "...");
            FileTransferUtil.LineReader reader = () -> connection.receiveResponse(30);
            FileTransferUtil.receiveFile(reader, destPath, fileSize, "download");
            boolean valid = ChecksumUtil.verify(destPath, checksum, ChecksumUtil.MD5);
            if (valid) {
                log("[Descarga] OK y verificado: " + destPath);
            } else {
                log("[Descarga] Checksum inválido. Archivo corrupto.");
                new File(destPath).delete();
            }
        } catch (IOException e) {
            log("[Error] Descarga fallida: " + e.getMessage());
        } finally {
            awaitingResponse = false;
        }
    }

    private void doListFiles(String command) {
        String response = sendAndWait(command);

        if (response == null) {
            log("[Error] Sin respuesta del servidor.");
            return;
        }
        if (response.startsWith(Protocol.ERROR)) {
            log("[Listar] " + response);
            return;
        }

        tableModel.setRowCount(0);
        String payload = response.substring(response.indexOf(Protocol.SEP) + 1);

        if (payload.contains(";;")) {
            for (String f : payload.split(";;")) {
                String trimmed = f.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split("\\|");
                    if (cols.length >= 3) {
                        tableModel.addRow(new Object[]{
                            cols[0].trim(), cols[1].trim(), cols[2].trim()});
                    }
                }
            }
            log("[Listar] " + tableModel.getRowCount() + " archivo(s) cargados.");
        } else {
            log("[Listar] " + payload);
        }
    }

    private void startNotificationListener() {
        Thread notifier = new Thread(() -> {
            while (connection.isConnected()) {
                // Pause while a command is waiting for its direct response
                if (!awaitingResponse) {
                    String msg = connection.pollNotification();
                    if (msg != null) {
                        handleAsyncMessage(msg);
                    }
                }
                try {
                    Thread.sleep(150);
                } catch (InterruptedException ignored) {
                }
            }
        });
        notifier.setDaemon(true);
        notifier.start();
    }

    /**
     * Routes an asynchronous server message to the right place: notification
     * log, chat area, or connected-users list.
     *
     * @param msg the raw message including its protocol prefix
     */
    private void handleAsyncMessage(String msg) {
        if (msg.startsWith(Protocol.CHAT_MSG)) {
            // Format: CHAT_MSG|sender|text
            String[] parts = msg.split("\\" + Protocol.SEP, 3);
            if (parts.length >= 3) {
                String sender = parts[1];
                String text = parts[2];
                SwingUtilities.invokeLater(() -> {
                    chatArea.append(sender + ": " + text + "\n");
                    chatArea.setCaretPosition(chatArea.getDocument().getLength());
                });
            }
        } else if (msg.startsWith(Protocol.USER_LIST)) {
            // Format: USER_LIST|user1,user2,user3,
            String payload = msg.substring(msg.indexOf(Protocol.SEP) + 1);
            SwingUtilities.invokeLater(() -> {
                userListModel.clear();
                if (!payload.trim().isEmpty()) {
                    for (String u : payload.split(",")) {
                        if (!u.trim().isEmpty()) {
                            userListModel.addElement("● " + u.trim());
                        }
                    }
                }
            });
        } else if (msg.startsWith(Protocol.NOTIFICATION)) {
            String text = msg.substring(msg.indexOf(Protocol.SEP) + 1);
            SwingUtilities.invokeLater(() -> log("🔔 [Notificación] " + text));
        }
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}
