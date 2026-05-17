package model;



public class Camion extends Vehicule implements Assurable, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private double poidsMax;

    public Camion(String immatriculation, String marque,
                  String modele, double prixBase, double poidsMax) {
        super(immatriculation, marque, modele, prixBase);
        this.poidsMax = poidsMax;
    }

    @Override
    public double calculerPrixLocation(int jours) {
        return prixBase * jours * 1.2; // majoration 20%
    }

    @Override
    public void afficherInfos() {
        super.afficherInfos();
        System.out.println("Poids max : " + poidsMax + " t");
        System.out.println("------------------------------");
    }

    public double getPoidsMax()          { return poidsMax; }
    public void setPoidsMax(double p)    { poidsMax = p; }

     @Override
    public double calculerPrimeAssurance() {
        return 0.0; // jamais assuré
    }

    @Override
    public boolean estAssurable() {
        return false;
    }
}
