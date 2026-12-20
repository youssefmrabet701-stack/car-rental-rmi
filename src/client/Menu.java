package client;

import common.AgenceException;
import common.ServiceConsultation;
import common.Voiture;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/** Text menu shared by the client and mechanic programs. */
public class Menu {
    public interface Action {
        String executer() throws RemoteException, AgenceException;
    }

    public final String id;
    private final String role;
    private final Scanner sc = new Scanner(System.in);
    private final List<String> libelles = new ArrayList<>();
    private final List<Action> actions = new ArrayList<>();

    public Menu(String role) {
        this.role = role;
        this.id = lire("Identifiant " + role + " : ");
    }

    public Menu option(String libelle, Action action) {
        libelles.add(libelle);
        actions.add(action);
        return this;
    }

    public Menu consultation(ServiceConsultation svc) {
        return option("Lister les voitures", () -> texte(svc.listerVoitures()))
                .option("Lister les voitures disponibles", () -> texte(svc.listerDisponibles()))
                .option("Etat du garage", () -> svc.garagePlein() ? "Garage PLEIN" : "Garage VIDE");
    }

    public String lire(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    public void lancer() {
        while (true) {
            System.out.println("\n--- " + role + " " + id + " ---");
            for (int i = 0; i < libelles.size(); i++)
                System.out.println((i + 1) + ". " + libelles.get(i));
            System.out.println("0. Quitter");
            String choix = lire("Choix : ");
            if (choix.equals("0")) return;
            try {
                System.out.println(actions.get(Integer.parseInt(choix) - 1).executer());
            } catch (AgenceException e) {
                System.out.println("REFUSE : " + e.getMessage());
            } catch (RemoteException e) {
                System.out.println("ERREUR RMI : " + e.getMessage());
            } catch (NumberFormatException | IndexOutOfBoundsException e) {
                System.out.println("Choix invalide.");
            }
        }
    }

    private static String texte(List<Voiture> voitures) {
        return voitures.isEmpty() ? "(aucune voiture)"
                : voitures.stream().map(Voiture::toString).collect(Collectors.joining("\n"));
    }
}
