package common;

import java.io.Serializable;

public class Voiture implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String immatriculation;
    private final String modele;
    private Etat etat = Etat.DISPONIBLE;
    private String locataireId; // only meaningful while etat == LOUEE

    public Voiture(String immatriculation, String modele) {
        this.immatriculation = immatriculation;
        this.modele = modele;
    }

    public String getImmatriculation() { return immatriculation; }
    public Etat getEtat() { return etat; }
    public void setEtat(Etat etat) { this.etat = etat; }
    public String getLocataireId() { return locataireId; }
    public void setLocataireId(String locataireId) { this.locataireId = locataireId; }

    @Override
    public String toString() {
        return immatriculation + " (" + modele + ") - " + etat;
    }
}
