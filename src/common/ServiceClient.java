package common;

import java.rmi.RemoteException;

public interface ServiceClient extends ServiceConsultation {
    Voiture louer(String clientId, String immat) throws RemoteException, AgenceException;
    void rendre(String clientId, String immat) throws RemoteException, AgenceException;
    void deposerAuGarage(String clientId, String immat) throws RemoteException, AgenceException;
}
