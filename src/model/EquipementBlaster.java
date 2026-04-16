package model;

public class EquipementBlaster extends Equipement {

    public EquipementBlaster() {
        super("Blaster");
    }

    /**
     * Enlève tout le sable d'une case en une seule utilisation.
     *
     * @param desert le désert de la partie
     * @param cible la case ciblée
     * @return true si l'action a réussi, false sinon
     */
    @Override
    public boolean utiliserBlaster(Desert desert, Case cible) {
        if (desert == null || cible == null) return false;
        return desert.blasterCase(cible);
    }
}
