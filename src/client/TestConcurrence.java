package client;

import common.AgenceException;
import common.ServiceClient;
import java.rmi.Naming;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;

/** Simultaneous requests: each thread acts as a separate client. */
public class TestConcurrence {
    private static class Tache {
        final String nom;
        final Callable<Object> action;
        Tache(String nom, Callable<Object> action) { this.nom = nom; this.action = action; }
    }

    public static void main(String[] args) throws Exception {
        ServiceClient svc = (ServiceClient) Naming.lookup("rmi://localhost:1099/ServiceClient");

        System.out.println("=== Test 1 : C1 et C2 louent 101TUN en meme temps ===");
        enParallele(new Tache("C1 louer 101TUN", () -> svc.louer("C1", "101TUN")),
                    new Tache("C2 louer 101TUN", () -> svc.louer("C2", "101TUN")));

        System.out.println("\n=== Test 2 : deux voitures tombent en panne en meme temps ===");
        svc.louer("C1", "102TUN");
        svc.louer("C2", "103TUN");
        enParallele(new Tache("C1 depose 102TUN", () -> { svc.deposerAuGarage("C1", "102TUN"); return "voiture deposee"; }),
                    new Tache("C2 depose 103TUN", () -> { svc.deposerAuGarage("C2", "103TUN"); return "voiture deposee"; }));
    }

    private static void enParallele(Tache... taches) throws InterruptedException {
        CountDownLatch depart = new CountDownLatch(1); // releases all threads together
        Thread[] threads = new Thread[taches.length];
        for (int i = 0; i < taches.length; i++) {
            Tache t = taches[i];
            threads[i] = new Thread(() -> {
                try {
                    depart.await();
                    System.out.println(t.nom + " -> OK : " + t.action.call());
                } catch (AgenceException e) {
                    System.out.println(t.nom + " -> REFUSE : " + e.getMessage());
                } catch (Exception e) {
                    System.out.println(t.nom + " -> ERREUR : " + e);
                }
            });
            threads[i].start();
        }
        depart.countDown();
        for (Thread th : threads) th.join();
    }
}
