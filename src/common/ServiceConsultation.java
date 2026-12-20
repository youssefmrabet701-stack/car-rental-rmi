package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ServiceConsultation extends Remote {
    List<Voiture> listerVoitures() throws RemoteException;
    List<Voiture> listerDisponibles() throws RemoteException;
    boolean garagePlein() throws RemoteException;
}
