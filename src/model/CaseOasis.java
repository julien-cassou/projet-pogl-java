package model;

import java.util.ArrayList;

public class CaseOasis extends Case {
    public CaseOasis(int x, int y) {
        super(x, y, false);
    }

    @Override
    public void effetExploration(ArrayList<Joueur> joueurs) {
        for (Joueur j : joueurs) {
            if (j.getPosition().equals(this)) {
                j.boire(2);
            }
        }
    }

    @Override
    public String toString() {
        return "OASIS";
    }
}
