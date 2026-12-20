package common;

import java.rmi.RemoteException;

public interface ServiceMecanicien extends ServiceConsultation {
    Voiture recupererVoiture(String mecanoId) throws RemoteException, AgenceException;
    void terminerReparation(String mecanoId, String immat) throws RemoteException, AgenceException;
}
