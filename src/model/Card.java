package model;

public class Card {

    public enum TypeCarte {
        EQUIPEMENT_BLASTER,
        EQUIPEMENT_BOUCLIER,
        EQUIPEMENT_JETPACK,
        EQUIPEMENT_VISION,
        TEMPETE,
        VAGUE_CHALEUR,
        SOUFFLE;
    }

    private TypeCarte t;
    private int force = -1;
    private Direction d = null;

    public Card(TypeCarte t) {
        this.t = t;
    }

    public Card(TypeCarte t, int f, Direction d) {
        this.t = t;
        this.force = f;
        this.d = d;
    }

    // Getters
    public Direction getDirection() { return this.d; }
    public int getForce() { return this.force; }
    public TypeCarte getType() { return this.t; }
}
