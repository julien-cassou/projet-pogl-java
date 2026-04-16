package model;

public abstract class Equipement {
    private final String nom;

    public Equipement(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return this.nom;
    }

    @Override
    public String toString() {
        return this.nom;
    }

    public boolean utiliserBouclier(Joueur joueur) {
        return false;
    }

    public boolean utiliserBlaster(Desert desert, Case cible) {
        return false;
    }

    public boolean utiliserJetpack(Desert desert, Joueur porteur, Case destination, Joueur autreJoueur) {
        return false;
    }

    public String utiliserVision(Desert desert, Case cible) {
        return null;
    }
}
