package model;

public class CaseIndice extends Case {
    private Piece p;
    private boolean estLigne;
    private CaseIndice pair;
    public CaseIndice(int x, int y, Piece p, boolean b) {
        super(x, y, false);
        this.p = p;
        this.estLigne = b;
        this.pair = null;
    }

    /**
     * Méthode utilisée pour le calcul des coords de la Pièce indiquée
     * par ses deux CasesIndices.
     * @return la position de la Pièce dans le désert, ou null en cas d'erreur.
     */
    public int[] calculCoordPiece() {
        if (this.pair == null) return null;
        if (this.estLigne) return new int[]{this.pair.getX(), this.getY()};
        else return new int[]{this.getX(), this.pair.getY()};
    }

    // Setter
    public void setPair(CaseIndice p) { this.pair = p; }

    // Getters
    public Piece getPiece() { return this.p; }
    public boolean estLigne() { return this.estLigne; }
    public CaseIndice getPair() { return this.pair; }
}
