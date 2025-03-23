import service.AdminServiceImpl;
import service.UserServiceImpl;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Server {

    public static void main(String[] args) throws RemoteException {
        Registry registry = LocateRegistry.createRegistry(12345);

        // If the client is currently in the admin page, use this
        AdminServiceImpl adminService = new AdminServiceImpl();
        registry.rebind("adminservice", adminService);
        System.out.println("Admin service stub accessed...");

        // If the client is currently in the user page, use this
        UserServiceImpl userService = new UserServiceImpl();
        registry.rebind("userservice", userService);
        System.out.println("User service stub accessed...");


    }
}
