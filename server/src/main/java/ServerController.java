import service.AdminServiceImpl;
import service.UserServiceImpl;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.logging.Logger;

/**
 * Manages the RMI Server for starting and stopping.
 */
public class ServerController {
    private static final Logger logger = Logger.getLogger(ServerController.class.getName());
    private static final int REGISTRY_PORT = 1234;
    private Registry registry;
    private boolean serverRunning = false;

    /**
     * Starts RMI by creating registry and binding remote service implementations.
     *
     * @return {@code true} if server was successfully started;
     *         {@code false} if server was already running or an error occurred during startup.
     */
    public boolean startServer() {
        if (serverRunning) return false;

        try {
            registry = LocateRegistry.createRegistry(1234);
            registry.rebind("adminservice", new AdminServiceImpl());
            registry.rebind("userservice", new UserServiceImpl());
            System.out.println("RMI Server started...");
            serverRunning = true;
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Stops RMI server by running registry and releasing resources.
     *
     * @return {@code true} if server was successfully stopped;
     *         {@code false} if server was not running or an error occurred during shutdown.
     */
    public boolean stopServer() {
        if (!serverRunning) return false;

        try {
            // Undo export the registry for clean shutdown
            UnicastRemoteObject.unexportObject(registry, true);
            System.out.println("RMI Server stopped...");
            serverRunning = false;
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Checks if RMI server is currently running.
     *
     * @return {@code true} if server is running;
     *         {@code false} otherwise.
     */
    public boolean isServerRunning() {
        return serverRunning;
    }
}
