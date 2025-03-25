import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * {@code ServerApp} class provides simple swing GUI control panel to start and stop RMI server.
 * {@link ServerController} mages the server state and provides status updates through label,
 */
public class ServerApp {
    private final ServerController serverController = new ServerController();
    private final JLabel statusLabel = new JLabel("Server is currently stopped.");

    /**
     * Driver method
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ServerApp::new);
    }

    /**
     * Constructs GUI for the server control panel
     * Initializes JFrame, add buttons, and up action listeners for user interactions.
     */
    public ServerApp() {
        JFrame frame = new JFrame("RMI Server Control Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 150);
        frame.setLayout(new BorderLayout(10, 10));

        JButton startButton = new JButton("Start Server");
        JButton stopButton = new JButton("Stop Server");

        // Action listener for the "Start Server" button
        startButton.addActionListener((ActionEvent e) -> {
            if (serverController.startServer()) {
                statusLabel.setText("Server is running.");
            } else {
                statusLabel.setText("Failed to start or already running.");
            }
        });

        // Action listener for the "Stop Server" button
        stopButton.addActionListener((ActionEvent e) -> {
            if (serverController.stopServer()) {
                statusLabel.setText("Server has been stopped.");
            } else {
                statusLabel.setText("Failed to stop or already stopped.");
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);

        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new FlowLayout());
        statusPanel.add(statusLabel);

        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(statusPanel, BorderLayout.SOUTH);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
