package server;

import common.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.stream.Collectors;

/** Remote object: offers the services and holds the shared resources.
 *  Every method is synchronized on this single instance => one request at a time. */
public class ServiceAgenceImpl extends UnicastRemoteObject implements ServiceClient, ServiceMecanicien {
    private final Map<String, Voiture> voitures = new LinkedHashMap<>();
    private final Garage garage = new Garage();
    private final Set<String> clients = new HashSet<>(Arrays.asList("C1", "C2", "C3"));
    private final Set<String> mecaniciens = new HashSet<>(Arrays.asList("M1", "M2"));

    public ServiceAgenceImpl() throws RemoteException {
        voitures.put("101TUN", new Voiture("101TUN", "Clio"));
        voitures.put("102TUN", new Voiture("102TUN", "Golf"));
        voitures.put("103TUN", new Voiture("103TUN", "Picanto"));
    }

    // ---- checks ----
    private void verifier(String id, Set<String> role, String nomRole) throws AgenceException {
        if (role.contains(id)) return;
        if (clients.contains(id) || mecaniciens.contains(id))
            throw new OperationNonAutoriseeException(id + " n'est pas " + nomRole);
        throw new PersonneInconnueException("Personne inconnue : " + id);
    }

    private Voiture trouver(String immat) throws AgenceException {
        Voiture v = voitures.get(immat);
        if (v == null) throw new VoitureInconnueException("Voiture inconnue : " + immat);
        return v;
    }

    private Voiture voitureLouee(String clientId, String immat) throws AgenceException {
        verifier(clientId, clients, "un client");
        Voiture v = trouver(immat);
        if (v.getEtat() != Etat.LOUEE || !clientId.equals(v.getLocataireId()))
            throw new OperationNonAutoriseeException(clientId + " n'a pas loue " + immat);
        return v;
    }

    // ---- consultation ----
    public synchronized List<Voiture> listerVoitures() {
        return new ArrayList<>(voitures.values());
    }

    public synchronized List<Voiture> listerDisponibles() {
        return voitures.values().stream()
                .filter(v -> v.getEtat() == Etat.DISPONIBLE)
                .collect(Collectors.toList());
    }

    public synchronized boolean garagePlein() { return garage.estPlein(); }

    // ---- clients ----
    public synchronized Voiture louer(String clientId, String immat) throws AgenceException {
        verifier(clientId, clients, "un client");
        Voiture v = trouver(immat);
        if (v.getEtat() != Etat.DISPONIBLE)
            throw new VoitureIndisponibleException(immat + " n'est pas disponible (" + v.getEtat() + ")");
        v.setEtat(Etat.LOUEE);
        v.setLocataireId(clientId);
        System.out.println("[LOUER] " + clientId + " -> " + immat);
        return v;
    }

    public synchronized void rendre(String clientId, String immat) throws AgenceException {
        voitureLouee(clientId, immat).setEtat(Etat.DISPONIBLE);
        System.out.println("[RENDRE] " + clientId + " -> " + immat);
    }

    public synchronized void deposerAuGarage(String clientId, String immat) throws AgenceException {
        Voiture v = voitureLouee(clientId, immat);
        if (garage.estPlein()) throw new GaragePleinException("Garage plein");
        garage.deposer(v);
        v.setEtat(Etat.AU_GARAGE); // depositing ends the rental
        System.out.println("[PANNE] " + clientId + " depose " + immat);
    }

    // ---- mechanics ----
    public synchronized Voiture recupererVoiture(String mecanoId) throws AgenceException {
        verifier(mecanoId, mecaniciens, "un mecanicien");
        if (!garage.estPlein()) throw new GarageVideException("Garage vide");
        Voiture v = garage.recuperer();
        v.setEtat(Etat.EN_REPARATION);
        System.out.println("[RECUPERER] " + mecanoId + " -> " + v.getImmatriculation());
        return v;
    }

    public synchronized void terminerReparation(String mecanoId, String immat) throws AgenceException {
        verifier(mecanoId, mecaniciens, "un mecanicien");
        Voiture v = trouver(immat);
        if (v.getEtat() != Etat.EN_REPARATION)
            throw new VoitureIndisponibleException(immat + " n'est pas en reparation");
        v.setEtat(Etat.DISPONIBLE);
        System.out.println("[REPARE] " + mecanoId + " -> " + immat);
    }
}
