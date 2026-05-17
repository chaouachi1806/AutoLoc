package service;

import model.Vehicule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Parc<T extends Vehicule> {
    private List<T> listeVehicules;

    public Parc() {
        this.listeVehicules = new ArrayList<>();
    }

    public void ajouter(T vehicule) {
        // Vérifier doublon immatriculation
        if (trouver(vehicule.getImmatriculation()) != null) {
            System.out.println("⚠️  Un véhicule avec l'immatriculation " + vehicule.getImmatriculation() + " existe déjà.");
            return;
        }
        listeVehicules.add(vehicule);
        System.out.println("✅ Véhicule ajouté : " + vehicule);
    }

    public void supprimer(String immatriculation) {
        T vehicule = trouver(immatriculation);
        if (vehicule != null) {
            if (vehicule.isEstLoue()) {
                System.out.println("⚠️  Impossible de supprimer : le véhicule est actuellement loué.");
                return;
            }
            listeVehicules.remove(vehicule);
            System.out.println("✅ Véhicule " + immatriculation + " supprimé du parc.");
        } else {
            System.out.println("⚠️  Véhicule introuvable : " + immatriculation);
        }
    }

    public T trouver(String immatriculation) {
        return listeVehicules.stream()
                .filter(v -> v.getImmatriculation().equalsIgnoreCase(immatriculation))
                .findFirst()
                .orElse(null);
    }

    public List<T> getVehiculesDisponibles() {
        return listeVehicules.stream()
                .filter(v -> !v.isEstLoue())
                .collect(Collectors.toList());
    }

    public List<T> getVehiculesLoues() {
        return listeVehicules.stream()
                .filter(Vehicule::isEstLoue)
                .collect(Collectors.toList());
    }

    public List<T> trierParPrix() {
        return listeVehicules.stream()
                .sorted(Comparator.comparingDouble(Vehicule::getPrixBase))
                .collect(Collectors.toList());
    }

    public void afficherTous() {
        if (listeVehicules.isEmpty()) {
            System.out.println("  Aucun véhicule dans le parc.");
            return;
        }
        for (T v : listeVehicules) {
            v.afficherInfos();
        }
    }

    public int getTaille() {
        return listeVehicules.size();
    }

    public List<T> getListeVehicules() {
        return new ArrayList<>(listeVehicules);
    }
}
