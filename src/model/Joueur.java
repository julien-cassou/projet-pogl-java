package model;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public abstract class Joueur {
    private String nom;
    private Case position;
    private int id;
    private Color c;
    protected int eau;
    private ArrayList<Equipement> equipements;
    private boolean bouclierSolaireActif;

    public static final int EAU_MAX = 5;

    public Joueur(String nom, Case position, int id, Color c) {
        this.nom = nom;
        this.position = position;
        this.id = id;
        this.c = c;
        this.eau = 4;
        this.equipements = new ArrayList<>();
        this.bouclierSolaireActif = false;
    }

    /**
     * Méthode qui permet au joueur de boire de l'eau.
     * Vérifie que l'eau ne dépasse pas le seuil imposée.
     */
    public void boire(int quantite) {
        this.eau += quantite;
        if (this.eau > EAU_MAX) this.eau = EAU_MAX;
    }

    /**
     * Méthode qui permet de faire perdre un niveau d'eau au joueur,
     * utilisé en cas de sécheresse.
     */
    public void perdEau() {
        if (this.eau > 0) this.eau--;
    }

    /**
     * Méthode qui indique si le joueur est Mort de sécheresse.
     *
     * @return true si il n'a plus d'eau, false sinon.
     */
    public boolean estMort() {
        return this.eau == 0;
    }

    //GETTERS
    public Case getPosition() {
        return this.position;
    }

    public String getNom() {
        return nom;
    }

    public Color getColor() {
        return c;
    }

    public int getId() {
        return this.id;
    }

    public int getEau() {
        return this.eau;
    }

    public ArrayList<Equipement> getEquipements() {
        return this.equipements;
    }


    //SETTERS
    public void setPosition(Case position) {
        this.position = position;
    }

    public void ajouterEquipement(Equipement e) {
        if (e != null) {
            this.equipements.add(e);
        }
    }

    public void retirerEquipement(Equipement e) {
        this.equipements.remove(e);
    }

    public boolean activerBouclierSolaire() {
        if (this.bouclierSolaireActif) return false;
        this.bouclierSolaireActif = true;
        return true;
    }

    public boolean aBouclierSolaireActif() {
        return this.bouclierSolaireActif;
    }

    public void consommerBouclierSolaire() {
        this.bouclierSolaireActif = false;
    }

    public int getSableAEnlever() {
        return 1;
    }

    /**
     * Méthode qui renvoie les voisins potentielles du joueur.
     *
     * @param d le modèle Desert.
     * @return Une liste de joueurs.
     */
    public ArrayList<Joueur> getVoisin(Desert d) {
        ArrayList<Joueur> res = new ArrayList<>();
        for (Joueur j2 : d.getJoueurs()) {
            if (j2 != this && j2.getPosition().equals(this.getPosition())) {
                res.add(j2);
            }
        }
        return res;
    }

    /**
     * Méthode qui indique si le joueur peut se déplacer en diagonale.
     *
     * @return false, ce sera true pour L'Explorateur.
     */
    public boolean peutActionDiag() {
        return false;
    }

    abstract public ImageIcon getImage();
}
