import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * {@code ServerApp} class provides simple swing GUI control panel to start and stop RMI server.
 * {@link ServerController} mages the server state and provides status updates through label,
 */
public class ServerApp {
    private JFrame frame;
    private JLabel statusLabel;
    private ServerController serverController;

    /**
     * Driver method
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ServerApp(new ServerController()));
    }

    /**
     * Constructs GUI for the server control panel
     * Initializes JFrame, add buttons, and up action listeners for user interactions.
     */
    public ServerApp(ServerController serverController) {
        this.serverController = serverController;

        frame = new JFrame("RMI Server Control Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        frame.setLayout(new BorderLayout());

        statusLabel = new JLabel("Server is currently stopped.");
        frame.add(createStatusPanel(), BorderLayout.NORTH);
        frame.add(createButtonPanel(), BorderLayout.CENTER);

        frame.setLocationRelativeTo(null);  // Center on screen
        frame.setVisible(true);
    }

    /**
     * Creates the panel containing Start and Stop buttons.
     *
     * @return the configured button panel
     */
    private  JPanel createButtonPanel() {
        JButton startButton = new JButton("Start Server");
        JButton stopButton = new JButton("Stop Server");

        Font buttonFont = new Font("SansSerif", Font.PLAIN, 14);
        startButton.setFont(buttonFont);
        stopButton.setFont(buttonFont);

        startButton.addActionListener((ActionEvent e) -> {
            if (serverController.startServer()) {
                statusLabel.setText("Server is running.");
            } else {
                statusLabel.setText("Failed to start or already running.");
            }
        });

        stopButton.addActionListener((ActionEvent e) -> {
            if (serverController.stopServer()) {
                statusLabel.setText("Server has been stopped.");
            } else {
                statusLabel.setText("Failed to stop or already stopped.");
            }
        });

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));

        JPanel startPanel = new JPanel();
        startPanel.add(startButton);

        JPanel stopPanel = new JPanel();
        stopPanel.add(stopButton);

        panel.add(startPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(stopPanel);

        return panel;
    }

    /**
     * Creates the panel containing the status label.
     *
     * @return the configured status panel
     */
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusPanel.add(statusLabel);
        return statusPanel;
    }
}
