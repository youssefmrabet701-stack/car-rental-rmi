package server;

import common.Voiture;

public class Garage {
    private Voiture voiture; // null = empty

    public boolean estPlein() { return voiture != null; }
    public void deposer(Voiture v) { voiture = v; }
    public Voiture recuperer() { Voiture v = voiture; voiture = null; return v; }
}
