import service.AdminServiceImpl;
import service.UserServiceImpl;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

import static utility.JSONService.logActivity;

/**
 * Integrates RMI server logic and a Swing-based control panel.
 */
public class Server {
    private Registry registry;
    private boolean isRunning = false;
    private JLabel statusLabel;
    private JButton startButton;
    private JButton stopButton;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Server::new);  // Launch GUI
    }

    public Server() {
        setupGUI();
    }

    /**
     * Initializes the Swing UI.
     */
    private void setupGUI() {
        JFrame frame = new JFrame("RMI Server Control Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        frame.setLayout(new BorderLayout());

        statusLabel = new JLabel("Server is currently stopped.");
        frame.add(createStatusPanel(), BorderLayout.NORTH);
        frame.add(createButtonPanel(), BorderLayout.CENTER);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createButtonPanel() {
        startButton = new JButton("Start Server");
        stopButton = new JButton("Stop Server");

        Font buttonFont = new Font("SansSerif", Font.PLAIN, 14);
        startButton.setFont(buttonFont);
        stopButton.setFont(buttonFont);

        // Disable the stop button since the server is stopped
        stopButton.setEnabled(false);

        startButton.addActionListener((ActionEvent e) -> {
            if (startServer()) {
                statusLabel.setText("Server is running.");
                startButton.setEnabled(false); // Disable Start button
                stopButton.setEnabled(true);  // Enable Stop button
            } else {
                statusLabel.setText("Failed to start or already running.");
            }
        });

        stopButton.addActionListener((ActionEvent e) -> {
            if (stopServer()) {
                statusLabel.setText("Server has been stopped.");
                startButton.setEnabled(true); // Enable Start button
                stopButton.setEnabled(false); // Disable Stop button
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

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusPanel.add(statusLabel);
        return statusPanel;
    }

    /**
     * Starts the RMI registry and binds services.
     */
    private boolean startServer() {
        if (isRunning) return false;

        try {
            registry = LocateRegistry.createRegistry(1234);

            AdminServiceImpl adminService = new AdminServiceImpl();
            UserServiceImpl userService = new UserServiceImpl();

            registry.rebind("adminservice", adminService);
            registry.rebind("userservice", userService);
            logActivity("System", "Start Server", "Admin and User services bound");
            System.out.println("Admin and User services bound.");
            isRunning = true;
            return true;
        } catch (RemoteException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            return false;
        }
    }

    /**
     * Stops the RMI registry.
     */
    private boolean stopServer() {
        if (!isRunning) return false;

        try {
            UnicastRemoteObject.unexportObject(registry, true);
            logActivity("System", "Stop Server", "RMI registry stopped");
            System.out.println("RMI registry stopped.");
            isRunning = false;
            return true;
        } catch (Exception e) {
            System.err.println("Failed to stop server: " + e.getMessage());
            return false;
        }
    }
}