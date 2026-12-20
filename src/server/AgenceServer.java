package server;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class AgenceServer {
    public static void main(String[] args) throws Exception {
        LocateRegistry.createRegistry(1099);
        ServiceAgenceImpl services = new ServiceAgenceImpl();
        Naming.rebind("rmi://localhost:1099/ServiceClient", services);
        Naming.rebind("rmi://localhost:1099/ServiceMecanicien", services);
        System.out.println("Serveur pret sur le port 1099.");
    }
}
