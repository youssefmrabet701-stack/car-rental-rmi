package client;

import common.ServiceMecanicien;
import java.rmi.Naming;

public class MecanoApp {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        ServiceMecanicien svc = (ServiceMecanicien) Naming.lookup("rmi://" + host + ":1099/ServiceMecanicien");

        Menu m = new Menu("Mecanicien");
        m.consultation(svc)
         .option("Recuperer la voiture du garage",
                 () -> "Vous reparez : " + svc.recupererVoiture(m.id))
         .option("Terminer une reparation",
                 () -> { svc.terminerReparation(m.id, m.lire("Immatriculation : ")); return "Reparation terminee, voiture disponible."; })
         .lancer();
    }
}
