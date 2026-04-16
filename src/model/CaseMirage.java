package model;

import java.util.ArrayList;

public class CaseMirage extends Case {
    public CaseMirage(int x, int y) {
        super(x, y, false);
    }

    @Override
    public void effetExploration(ArrayList<Joueur> joueurs) {
        System.out.println("C'était un mirage, pas d'eau ici !");
    }

    @Override
    public String toString() {
        return "Mirage";
    }
}
