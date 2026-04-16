package model;

public class EquipementVision extends Equipement {

    public EquipementVision() {
        super("Appareil de vision");
    }

    /**
     * Permet de voir ce qu'il y a sur une case sans l'explorer.
     *
     * @param desert le désert de la partie
     * @param cible la case ciblée
     * @return une description de la case, ou null si erreur
     */
    public String utiliserVision(Desert desert, Case cible) {
        if (desert == null || cible == null) return null;
        return desert.voirCase(cible);
    }
}
