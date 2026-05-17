package model;
import java.io.Serializable;



import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Location  implements Serializable {
    private static final long serialVersionUID = 1L;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Vehicule  vehicule;
    private boolean   estAssure;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public Location(LocalDate dateDebut, LocalDate dateFin,
                    Vehicule vehicule, boolean estAssure) {
        this.dateDebut = dateDebut;
        this.dateFin   = dateFin;
        this.vehicule  = vehicule;
        this.estAssure = estAssure;
    }

    public int dureeEnJours() {
        return (int) ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    public double getMontantTotal() {
        int    jours        = dureeEnJours();
        double prixLocation = vehicule.calculerPrixLocation(jours);
        double prime        = 0;

        if (estAssure && vehicule instanceof Assurable a) {
            prime = a.calculerPrimeAssurance() * jours;
        }
        return prixLocation + prime;
    }

    public void afficherFacture() {
        int    jours = dureeEnJours();
        double loc   = vehicule.calculerPrixLocation(jours);
        double prime = 0;
        if (estAssure && vehicule instanceof Assurable a)
            prime = a.calculerPrimeAssurance() * jours;

        System.out.println("========== FACTURE ==========");
        System.out.println("Véhicule : " + vehicule.getMarque()
                         + " " + vehicule.getModele());
        System.out.println("Du       : " + dateDebut.format(FMT));
        System.out.println("Au       : " + dateFin.format(FMT));
        System.out.println("Durée    : " + jours + " jour(s)");
        System.out.println("-----------------------------");
        System.out.printf ("Location : %.2f dt%n", loc);
        if (estAssure)
            System.out.printf("Assurance: %.2f dt%n", prime);
        System.out.printf ("TOTAL    : %.2f dt%n", getMontantTotal());
        System.out.println("=============================");
    }

    // Getters
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin()   { return dateFin; }
    public Vehicule  getVehicule()  { return vehicule; }
    public boolean   isEstAssure()  { return estAssure; }

    @Override
    public String toString() {
        return String.format("%s -> %s | %s %s | %dj | %.2f dt",
            dateDebut.format(FMT), dateFin.format(FMT),
            vehicule.getMarque(), vehicule.getModele(),
            dureeEnJours(), getMontantTotal());
    }
}
