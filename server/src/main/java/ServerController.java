import service.AdminServiceImpl;
import service.UserServiceImpl;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/**
 * Controls the lifecycle of the RMI Server (start/stop).
 */
public class ServerController {
    private Registry registry;
    private boolean isRunning = false;

    /**
     * Starts the RMI registry and binds services.
     *
     * @return true if the server started successfully; false otherwise
     */
    public boolean startServer() {
        if (isRunning) {
            System.out.println("Server is already running.");
            return false;
        }

        try {
            registry = LocateRegistry.createRegistry(1234);

            AdminServiceImpl adminService = new AdminServiceImpl();
            UserServiceImpl userService = new UserServiceImpl();

            registry.rebind("adminservice", adminService);
            registry.rebind("userservice", userService);

            isRunning = true;
            System.out.println("Server started. Admin and User services bound.");
            return true;
        } catch (RemoteException e) {
            System.err.println("Error starting server: " + e.getMessage());
            return false;
        }
    }

    /**
     * Stops the RMI registry and unbinds services.
     *
     * @return true if the server was stopped; false otherwise
     */
    public boolean stopServer() {
        if (!isRunning) {
            System.out.println("Server is not running.");
            return false;
        }

        try {
            UnicastRemoteObject.unexportObject(registry, true);
            isRunning = false;
            System.out.println("Server stopped successfully.");
            return true;
        } catch (Exception e) {
            System.err.println("Error stopping server: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns the current server running state.
     *
     * @return true if the server is running
     */
    public boolean isServerRunning() {
        return isRunning;
    }
}