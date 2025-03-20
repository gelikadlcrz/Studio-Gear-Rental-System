package com.team04.midproject.client.user;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class UserApplication {

    Registry registry = LocateRegistry.getRegistry("localhost", 12345);


}
