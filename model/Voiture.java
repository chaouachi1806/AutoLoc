package model;



public class Voiture extends Vehicule implements Assurable , java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private int nombrePortes;

    public Voiture(String immatriculation, String marque,
                   String modele, double prixBase, int nombrePortes) {
        super(immatriculation, marque, modele, prixBase);
        this.nombrePortes = nombrePortes;
    }

    @Override
    public double calculerPrixLocation(int jours) {
        return prixBase * jours; // pas de majoration
    }

    @Override
    public void afficherInfos() {
        super.afficherInfos();
        System.out.println("Portes : " + nombrePortes);
        System.out.println("------------------------------");
    }

    public int getNombrePortes()            { return nombrePortes; }
    public void setNombrePortes(int n)      { nombrePortes = n; }
     @Override
    public double calculerPrimeAssurance() {
        return 10.0; // 10 dt/jour
    }

    @Override
    public boolean estAssurable() {
        return nombrePortes >= 4;
    }
}
