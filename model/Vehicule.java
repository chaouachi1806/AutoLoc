package model;
import java.io.Serializable;


public abstract class Vehicule implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String immatriculation;
    protected String marque;
    protected String modele;
    protected double prixBase;
    private boolean estLoue;

    public Vehicule(String immatriculation, String marque,
                    String modele, double prixBase) {
        this.immatriculation = immatriculation;
        this.marque          = marque;
        this.modele          = modele;
        this.prixBase        = prixBase;
        this.estLoue         = false;
    }

    // Méthode abstraite → chaque classe fille doit l'implémenter
    public abstract double calculerPrixLocation(int jours);

    public void afficherInfos() {
        System.out.println("------------------------------");
        System.out.println("Immat  : " + immatriculation);
        System.out.println("Marque : " + marque);
        System.out.println("Modele : " + modele);
        System.out.printf ("Prix/j : %.2f dt%n", prixBase);
        System.out.println("Dispo  : " + (estLoue ? "Non" : "Oui"));
        System.out.println("------------------------------");
    }

    // Getters
    public String getImmatriculation() { return immatriculation; }
    public String getMarque()          { return marque; }
    public String getModele()          { return modele; }
    public double getPrixBase()        { return prixBase; }
    public boolean isEstLoue()         { return estLoue; }

    // Setters
    public void setImmatriculation(String i) { immatriculation = i; }
    public void setMarque(String m)          { marque = m; }
    public void setModele(String m)          { modele = m; }
    public void setPrixBase(double p)        { prixBase = p; }
    public void setEstLoue(boolean e)        { estLoue = e; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s - %.2f dt/j - %s",
            immatriculation, marque, modele,
            prixBase, estLoue ? "Loué" : "Disponible");
    }
}
    

