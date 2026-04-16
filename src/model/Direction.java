package model;

public enum Direction {
    HAUT, BAS, GAUCHE, DROITE,
    HAUT_GAUCHE, HAUT_DROIT, BAS_GAUCHE, BAS_DROIT;

    /**
     * Méthode qui donne la direction opposée à l'instance souhaitée.
     * @return La direction opposée à `this`.
     */
    public Direction dirOpposee() {
        switch(this) {
            case HAUT : return BAS;
            case BAS : return HAUT;
            case DROITE : return GAUCHE;
            case GAUCHE : return DROITE;
            case HAUT_GAUCHE: return BAS_DROIT;
            case HAUT_DROIT: return BAS_GAUCHE;
            case BAS_GAUCHE: return HAUT_DROIT;
            case BAS_DROIT: return HAUT_GAUCHE;
            default : return null;
        }
    }

    public boolean estDiag() {
        return this == HAUT_GAUCHE || this == HAUT_DROIT ||
                this == BAS_DROIT || this == BAS_GAUCHE;
    }
}
