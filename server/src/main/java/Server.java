import service.UserServiceImpl;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class Server {
    public static void main(String[] args) {
        try {
            UserServiceImpl userService = new UserServiceImpl();
            Registry reg = LocateRegistry.createRegistry(1234);

            reg.rebind("userservice", userService);
            System.out.println("message server running...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
