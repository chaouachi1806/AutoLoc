import exceptions.PermisManquantException;
import exceptions.VehiculeIndisponibleException;
import exceptions.VehiculeNonAssurableException;
import model.*;
import service.Parc;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    static Parc<Vehicule> parc = new Parc<>();
    static List<Client> clients = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        chargerDonneesDemo();
        int choix;
        do {
            afficherMenu();
            choix = lireInt("Votre choix : ");
            System.out.println();
            switch (choix) {
                case 1 -> ajouterVehicule();
                case 2 -> afficherVehicules();
                case 3 -> ajouterClient();
                case 4 -> louerVehicule();
                case 5 -> retournerVehicule();
                case 6 -> afficherLocations();
                case 7 -> afficherDepenses();
                case 8 -> rechercherVehicule();
                case 9 -> afficherStatistiques();
                case 10 -> trierVehicules();
                case 0 -> System.out.println("👋 Au revoir !");
                default -> System.out.println("⚠️  Option invalide.");
            }
            if (choix != 0) pauseMenu();
        } while (choix != 0);
    }

    // ─── MENU ────────────────────────────────────────────────────────────────

    static void afficherMenu() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     🚗 AGENCE DE LOCATION DE VÉHICULES   ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1.  Ajouter un véhicule                 ║");
        System.out.println("║  2.  Afficher les véhicules              ║");
        System.out.println("║  3.  Ajouter un client                   ║");
        System.out.println("║  4.  Louer un véhicule                   ║");
        System.out.println("║  5.  Retourner un véhicule               ║");
        System.out.println("║  6.  Afficher les locations              ║");
        System.out.println("║  7.  Afficher dépenses d'un client       ║");
        System.out.println("║──────── Fonctionnalités bonus ───────────║");
        System.out.println("║  8.  Rechercher un véhicule              ║");
        System.out.println("║  9.  Statistiques du parc                ║");
        System.out.println("║  10. Trier véhicules par prix            ║");
        System.out.println("║  0.  Quitter                             ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ─── FONCTIONNALITÉS ─────────────────────────────────────────────────────

    static void ajouterVehicule() {
        System.out.println("=== AJOUTER UN VÉHICULE ===");
        System.out.println("Type : 1) Voiture  2) Moto  3) Camion");
        int type = lireInt("Choix : ");

        System.out.print("Immatriculation : "); String immat = sc.nextLine().trim().toUpperCase();
        System.out.print("Marque          : "); String marque = sc.nextLine().trim();
        System.out.print("Modèle          : "); String modele = sc.nextLine().trim();
        double prix = lireDouble("Prix/jour (dt)  : ");

        switch (type) {
            case 1 -> {
                int portes = lireInt("Nombre de portes : ");
                parc.ajouter(new Voiture(immat, marque, modele, prix, portes));
            }
            case 2 -> {
                int cyl = lireInt("Cylindrée (cm³)  : ");
                parc.ajouter(new Moto(immat, marque, modele, prix, cyl));
            }
            case 3 -> {
                double poids = lireDouble("Poids max (t)    : ");
                parc.ajouter(new Camion(immat, marque, modele, prix, poids));
            }
            default -> System.out.println("⚠️  Type invalide.");
        }
    }

    static void afficherVehicules() {
        System.out.println("=== VÉHICULES DU PARC ===");
        System.out.println("Afficher : 1) Tous  2) Disponibles  3) Loués");
        int choix = lireInt("Choix : ");
        List<Vehicule> liste = switch (choix) {
            case 2 -> parc.getVehiculesDisponibles();
            case 3 -> parc.getVehiculesLoues();
            default -> parc.getListeVehicules();
        };
        if (liste.isEmpty()) {
            System.out.println("  Aucun véhicule à afficher.");
        } else {
            liste.forEach(Vehicule::afficherInfos);
        }
    }

    static void ajouterClient() {
        System.out.println("=== AJOUTER UN CLIENT ===");
        System.out.print("ID     : "); String id = sc.nextLine().trim();
        if (trouverClient(id) != null) {
            System.out.println("⚠️  Un client avec cet ID existe déjà.");
            return;
        }
        System.out.print("Nom    : "); String nom = sc.nextLine().trim();
        System.out.print("Permis (o/n) : "); boolean permis = sc.nextLine().trim().equalsIgnoreCase("o");
        clients.add(new Client(id, nom, permis));
        System.out.println("✅ Client ajouté : " + nom + " | Permis: " + (permis ? "Oui" : "Non"));
    }

    static void louerVehicule() {
        System.out.println("=== LOUER UN VÉHICULE ===");
        System.out.print("ID client       : "); String idC = sc.nextLine().trim();
        Client client = trouverClient(idC);
        if (client == null) { System.out.println("⚠️  Client introuvable."); return; }

        System.out.print("Immatriculation : "); String immat = sc.nextLine().trim().toUpperCase();
        Vehicule v = parc.trouver(immat);
        if (v == null) { System.out.println("⚠️  Véhicule introuvable."); return; }

        LocalDate debut = lireDate("Date début (jj/mm/aaaa) : ");
        LocalDate fin   = lireDate("Date fin   (jj/mm/aaaa) : ");
        if (debut == null || fin == null) return;

        System.out.print("Assurance ? (o/n) : "); boolean assurer = sc.nextLine().trim().equalsIgnoreCase("o");

        try {
            client.louer(v, debut, fin, assurer);
            // Afficher la facture estimée
            System.out.println("\n--- Aperçu de la facture ---");
            client.getLocations().stream()
                    .filter(l -> l.getVehicule().getImmatriculation().equals(immat))
                    .findFirst()
                    .ifPresent(Location::afficherFacture);
        } catch (PermisManquantException e) {
            System.out.println("❌ Permis manquant : " + e.getMessage());
        } catch (VehiculeIndisponibleException e) {
            System.out.println("❌ Véhicule indisponible : " + e.getMessage());
        } catch (VehiculeNonAssurableException e) {
            System.out.println("❌ Non assurable : " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Erreur de date : " + e.getMessage());
        }
    }

    static void retournerVehicule() {
        System.out.println("=== RETOURNER UN VÉHICULE ===");
        System.out.print("ID client       : "); String idC = sc.nextLine().trim();
        Client client = trouverClient(idC);
        if (client == null) { System.out.println("⚠️  Client introuvable."); return; }

        System.out.print("Immatriculation : "); String immat = sc.nextLine().trim().toUpperCase();
        Vehicule v = parc.trouver(immat);
        if (v == null) { System.out.println("⚠️  Véhicule introuvable."); return; }

        client.retournerVehicule(v);
    }

    static void afficherLocations() {
        System.out.println("=== LOCATIONS EN COURS ===");
        System.out.println("1) Par client  2) Toutes");
        int choix = lireInt("Choix : ");
        if (choix == 1) {
            System.out.print("ID client : "); String id = sc.nextLine().trim();
            Client c = trouverClient(id);
            if (c == null) { System.out.println("⚠️  Client introuvable."); return; }
            c.afficherHistorique();
        } else {
            if (clients.isEmpty()) { System.out.println("  Aucun client."); return; }
            for (Client c : clients) {
                if (!c.getLocations().isEmpty()) c.afficherHistorique();
            }
        }
    }

    static void afficherDepenses() {
        System.out.println("=== DÉPENSES D'UN CLIENT ===");
        System.out.print("ID client : "); String id = sc.nextLine().trim();
        Client c = trouverClient(id);
        if (c == null) { System.out.println("⚠️  Client introuvable."); return; }
        System.out.printf("💰 Total dépensé par %s : %.2f dt%n", c.getNom(), c.getTotalDepenses());
    }

    // ─── FONCTIONNALITÉS SUPPLÉMENTAIRES ─────────────────────────────────────

    static void rechercherVehicule() {
        System.out.println("=== RECHERCHER UN VÉHICULE ===");
        System.out.print("Immatriculation : "); String immat = sc.nextLine().trim().toUpperCase();
        Vehicule v = parc.trouver(immat);
        if (v == null) {
            System.out.println("⚠️  Aucun véhicule trouvé avec l'immatriculation : " + immat);
        } else {
            v.afficherInfos();
            System.out.println("Simulation de prix :");
            for (int j : new int[]{1, 3, 7, 14, 30}) {
                System.out.printf("  %2d jour(s) : %.2f dt%n", j, v.calculerPrixLocation(j));
            }
        }
    }

    static void afficherStatistiques() {
        System.out.println("=== STATISTIQUES DU PARC ===");
        List<Vehicule> tous = parc.getListeVehicules();
        long dispo = parc.getVehiculesDisponibles().size();
        long loues = parc.getVehiculesLoues().size();
        long voitures = tous.stream().filter(v -> v instanceof Voiture).count();
        long motos    = tous.stream().filter(v -> v instanceof Moto).count();
        long camions  = tous.stream().filter(v -> v instanceof Camion).count();
        double revenu = clients.stream().flatMap(c -> c.getLocations().stream())
                               .mapToDouble(Location::getMontantTotal).sum();

        System.out.println("╔══════════════════════════════════╗");
        System.out.printf("║ Total véhicules   : %-12d║%n", tous.size());
        System.out.printf("║   ↳ Voitures      : %-12d║%n", voitures);
        System.out.printf("║   ↳ Motos         : %-12d║%n", motos);
        System.out.printf("║   ↳ Camions       : %-12d║%n", camions);
        System.out.printf("║ Disponibles       : %-12d║%n", dispo);
        System.out.printf("║ Loués             : %-12d║%n", loues);
        System.out.printf("║ Clients           : %-12d║%n", clients.size());
        System.out.printf("║ Revenu total (dt) : %-12.2f║%n", revenu);
        System.out.println("╚══════════════════════════════════╝");
    }

    static void trierVehicules() {
        System.out.println("=== VÉHICULES TRIÉS PAR PRIX/JOUR ===");
        List<Vehicule> tries = parc.trierParPrix();
        if (tries.isEmpty()) { System.out.println("  Aucun véhicule."); return; }
        System.out.printf("%-15s %-12s %-15s %10s %s%n",
                "Immat.", "Marque", "Modèle", "Prix/j", "Dispo");
        System.out.println("─".repeat(65));
        for (Vehicule v : tries) {
            System.out.printf("%-15s %-12s %-15s %8.2f dt  %s%n",
                    v.getImmatriculation(), v.getMarque(), v.getModele(),
                    v.getPrixBase(), v.isEstLoue() ? "❌ Loué" : "✅ Libre");
        }
    }

    // ─── UTILITAIRES ─────────────────────────────────────────────────────────

    static Client trouverClient(String id) {
        return clients.stream()
                .filter(c -> c.getId().equalsIgnoreCase(id))
                .findFirst().orElse(null);
    }

    static int lireInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Veuillez entrer un nombre entier.");
            }
        }
    }

    static double lireDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("⚠️  Veuillez entrer un nombre valide.");
            }
        }
    }

    static LocalDate lireDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                return LocalDate.parse(s, fmt);
            } catch (DateTimeParseException e) {
                System.out.println("⚠️  Format invalide. Utilisez jj/mm/aaaa.");
            }
        }
    }

    static void pauseMenu() {
        System.out.print("\nAppuyez sur Entrée pour continuer...");
        sc.nextLine();
    }

    // ─── DONNÉES DE DÉMONSTRATION ─────────────────────────────────────────────

    static void chargerDonneesDemo() {
        parc.ajouter(new Voiture("TU-123-AB", "Renault", "Clio", 45.0, 5));
        parc.ajouter(new Voiture("TU-456-CD", "Peugeot", "208", 50.0, 3));
        parc.ajouter(new Moto("TU-789-EF", "Yamaha", "MT-07", 35.0, 689));
        parc.ajouter(new Moto("TU-101-GH", "Honda", "CB125", 25.0, 125));
        parc.ajouter(new Camion("TU-202-IJ", "Mercedes", "Actros", 120.0, 18.0));

        clients.add(new Client("C001", "Ali Ben Salah", true));
        clients.add(new Client("C002", "Sara Meddeb", true));
        clients.add(new Client("C003", "Khaled Triki", false));

        System.out.println("✅ Données de démonstration chargées (5 véhicules, 3 clients).");
    }
}
