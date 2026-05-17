import model.*;
import service.Parc;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class sauvegarde {

    private static final String FICHIER_PARC    = "parc.dat";
    private static final String FICHIER_CLIENTS = "clients.dat";

    // ─── SAUVEGARDER ─────────────────────────────────────────

    public static void sauvegarder(Parc<Vehicule> parc, List<Client> clients) {
        sauvegarderParc(parc);
        sauvegarderClients(clients);
    }

    private static void sauvegarderParc(Parc<Vehicule> parc) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(FICHIER_PARC))) {
            oos.writeObject(parc.getListeVehicules());
            System.out.println("✅ Parc sauvegardé.");
        } catch (IOException e) {
            System.out.println("❌ Erreur sauvegarde parc : " + e.getMessage());
        }
    }

    private static void sauvegarderClients(List<Client> clients) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(FICHIER_CLIENTS))) {
            oos.writeObject(clients);
            System.out.println("✅ Clients sauvegardés.");
        } catch (IOException e) {
            System.out.println("❌ Erreur sauvegarde clients : " + e.getMessage());
        }
    }

    // ─── CHARGER ─────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public static void charger(Parc<Vehicule> parc, List<Client> clients) {
        chargerParc(parc);
        chargerClients(clients);
    }

    @SuppressWarnings("unchecked")
    private static void chargerParc(Parc<Vehicule> parc) {
        File f = new File(FICHIER_PARC);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(FICHIER_PARC))) {
            List<Vehicule> liste = (List<Vehicule>) ois.readObject();
            for (Vehicule v : liste)
                parc.ajouter(v);
            System.out.println("✅ Parc chargé : " + liste.size() + " véhicule(s).");
        } catch (Exception e) {
            System.out.println("❌ Erreur chargement parc : " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void chargerClients(List<Client> clients) {
        File f = new File(FICHIER_CLIENTS);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(FICHIER_CLIENTS))) {
            List<Client> liste = (List<Client>) ois.readObject();
            clients.addAll(liste);
            System.out.println("✅ Clients chargés : " + liste.size() + " client(s).");
        } catch (Exception e) {
            System.out.println("❌ Erreur chargement clients : " + e.getMessage());
        }
    }
}
