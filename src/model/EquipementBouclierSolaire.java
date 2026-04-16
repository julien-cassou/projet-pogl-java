package model;

public class EquipementBouclierSolaire extends Equipement {

    public EquipementBouclierSolaire() {
        super("Bouclier solaire");
    }

    /**
     * Active le bouclier solaire du joueur.
     * Il sera consommé à la prochaine vague de chaleur subie.
     *
     * @param joueur le joueur qui utilise le bouclier
     * @return true si l'activation a réussi, false sinon
     */
    @Override
    public boolean utiliserBouclier(Joueur joueur) {
        if (joueur == null) return false;
        joueur.activerBouclierSolaire();
        return true;
    }
}
