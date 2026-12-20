package client;

import common.ServiceClient;
import java.rmi.Naming;

public class ClientApp {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        ServiceClient svc = (ServiceClient) Naming.lookup("rmi://" + host + ":1099/ServiceClient");

        Menu m = new Menu("Client");
        m.consultation(svc)
         .option("Louer une voiture",
                 () -> "Vous avez loue : " + svc.louer(m.id, m.lire("Immatriculation : ")))
         .option("Rendre une voiture",
                 () -> { svc.rendre(m.id, m.lire("Immatriculation : ")); return "Voiture rendue."; })
         .option("Deposer une voiture en panne au garage",
                 () -> { svc.deposerAuGarage(m.id, m.lire("Immatriculation : ")); return "Voiture deposee au garage."; })
         .lancer();
    }
}
