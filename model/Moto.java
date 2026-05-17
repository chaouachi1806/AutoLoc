package model;



public class Moto extends Vehicule implements Assurable, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private int cylindree;

    public Moto(String immatriculation, String marque,
                String modele, double prixBase, int cylindree) {
        super(immatriculation, marque, modele, prixBase);
        this.cylindree = cylindree;
    }

    @Override
    public double calculerPrixLocation(int jours) {
        return prixBase * jours * 0.9; // réduction 10%
    }

    @Override
    public void afficherInfos() {
        super.afficherInfos();
        System.out.println("Cylindrée : " + cylindree + " cm³");
        System.out.println("------------------------------");
    }

    public int getCylindree()         { return cylindree; }
    public void setCylindree(int c)   { cylindree = c; }

     @Override
    public double calculerPrimeAssurance() {
        return 8.0; // 8 dt/jour
    }

    @Override
    public boolean estAssurable() {
        return cylindree <= 125;
    }
}
