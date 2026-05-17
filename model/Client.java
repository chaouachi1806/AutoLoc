package model;
import java.io.Serializable;


import exceptions.PermisManquantException;
import exceptions.VehiculeIndisponibleException;
import exceptions.VehiculeNonAssurableException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Client implements Serializable {
    private static final long serialVersionUID = 1L;
    private String         id;
    private String         nom;
    private boolean        aPermis;
    private List<Location> locations;

    public Client(String id, String nom, boolean aPermis) {
        this.id        = id;
        this.nom       = nom;
        this.aPermis   = aPermis;
        this.locations = new ArrayList<>();
    }

    public void louer(Vehicule v, LocalDate debut, LocalDate fin,
                      boolean assurer)
            throws PermisManquantException,
                   VehiculeIndisponibleException,
                   VehiculeNonAssurableException {

        // 1. Vérifier le permis
        if (!aPermis)
            throw new PermisManquantException(
                nom + " n'a pas de permis.");

        // 2. Vérifier disponibilité
        if (v.isEstLoue())
            throw new VehiculeIndisponibleException(
                v.getImmatriculation() + " est déjà loué.");

        // 3. Vérifier dates
        if (!fin.isAfter(debut))
            throw new IllegalArgumentException(
                "La date de fin doit être après la date de début.");

        // 4. Vérifier assurance si demandée
        if (assurer && (!(v instanceof Assurable a) || !a.estAssurable()))
            throw new VehiculeNonAssurableException(
                v.getImmatriculation() + " ne peut pas être assuré.");

        // Tout ok → créer la location
        locations.add(new Location(debut, fin, v, assurer));
        v.setEstLoue(true);
        System.out.println("Location créée pour " + nom
            + " : " + v.getMarque() + " " + v.getModele());
    }

    public void retournerVehicule(Vehicule v) {
        Location aSuppr = null;
        for (Location loc : locations) {
            if (loc.getVehicule().getImmatriculation()
                   .equalsIgnoreCase(v.getImmatriculation())) {
                aSuppr = loc;
                break;
            }
        }
        if (aSuppr != null) {
            locations.remove(aSuppr);
            v.setEstLoue(false);
            System.out.println("Véhicule retourné : " + v.getImmatriculation());
        } else {
            System.out.println("Aucune location active pour ce véhicule.");
        }
    }

    public double getTotalDepenses() {
        return locations.stream()
                        .mapToDouble(Location::getMontantTotal)
                        .sum();
    }

    public void afficherHistorique() {
        System.out.println("=== Historique de " + nom + " ===");
        if (locations.isEmpty()) {
            System.out.println("Aucune location.");
            return;
        }
        for (Location loc : locations)
            System.out.println("  " + loc);
        System.out.printf("Total : %.2f dt%n", getTotalDepenses());
    }

    // Getters
    public String  getId()              { return id; }
    public String  getNom()             { return nom; }
    public boolean isAPermis()          { return aPermis; }
    public List<Location> getLocations(){ return new ArrayList<>(locations); }

    @Override
    public String toString() {
        return "[" + id + "] " + nom
            + " | Permis: " + (aPermis ? "Oui" : "Non")
            + " | Locations: " + locations.size();
    }
}
