package model;

public class EquipementJetpack extends Equipement {

    public EquipementJetpack() {
        super("Jetpack");
    }

    /**
     * Déplace le porteur sur n'importe quelle case valide.
     * Peut aussi emmener un autre joueur si celui-ci est sur la même case de départ.
     *
     * @param desert le désert de la partie
     * @param porteur le joueur qui utilise le jetpack
     * @param destination la case d'arrivée
     * @param autreJoueur le joueur éventuellement transporté (peut être null)
     * @return true si le déplacement a réussi, false sinon
     */
    @Override
    public boolean utiliserJetpack(Desert desert, Joueur porteur, Case destination, Joueur autreJoueur) {
        if (desert == null || porteur == null || destination == null) return false;
        return desert.deplacerJetpack(porteur, destination, autreJoueur);
    }
}
