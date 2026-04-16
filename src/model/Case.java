package model;

import java.util.ArrayList;

public class Case {
    private int x, y;
    private int niveauSable;
    private final boolean oeil;
    private boolean exploree;
    public static final int BLOQUEE = 2;  // Seuil du bloquage d'une Case.


    public Case(int x, int y, boolean o) {
        this.x = x;
        this.y = y;
        this.oeil = o;
        this.niveauSable = 0;
        this.exploree = false;
    }

    /**
     * Méthode permettant l'ajout de sable sur une case, à condition
     * qu'elle ne soit pas l'oeil de la tempête.
     */
    public void enSable() {
        if(!this.oeil) this.niveauSable++;
    }

    /**
     * Méthode permettant d'enlever du sable d'une case.
     */
    public void deSable() {
        if (this.niveauSable>0) this.niveauSable--;
    }

    /**
     * Révèle la case si elle n'est pas l'oeil de la tempête.
     */
    public void explorer() {
        if (!this.oeil) {
            this.exploree = true;
        }
    }


    // Getters
    public int getNiveauSable() {return this.niveauSable; }
    public boolean estOeil() { return this.oeil; }
    public int getX() { return this.x; }
    public int getY() { return this.y; }
    public boolean estExploree() { return this.exploree; }


    // Setters
    public void setNiveauSable(int s) {
        if(s >= 0) this.niveauSable = s;
    }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }



    /**
     * Méthode permettant de déterminer si la Case est inaccessible de part son
     * niveeau de sable.
     * @return true si son niveau de sable est supérieur ou égale à 2, false sinon.
     */
    public boolean estBloquee() {
        return this.oeil || this.niveauSable >= BLOQUEE;
    }

    /**
     * Méthode faussement abstraite, implémentée pour les cases spéciales.
     * Usage propre à chacunes d'entre elles.
     * @param joueurs La liste des joueurs participant à la partie en cours.
     */
    public void effetExploration(ArrayList<Joueur> joueurs) { };

    @Override
    public boolean equals(Object o) {
        if (o instanceof Case) {
            Case c = (Case) o;
            return c.getX() == this.x && c.getY() == this.y;
        }
        return false;
    }

    @Override
    public String toString() {
        if (this.oeil) return "O";
        if (!this.exploree) return "?";

        return this.niveauSable == 0 ? "#" : String.valueOf(this.niveauSable);
    }
}
