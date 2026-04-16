package model;

import java.util.ArrayList;

public class CaseTunnel extends Case {
    private CaseTunnel tp;

    public CaseTunnel(int x, int y) {
        super(x, y, false);
        this.tp = null;
    }

    // Setter
    public void setTP(CaseTunnel c) {
        this.tp = c;
    }

    // Getter
    public CaseTunnel getTP() { return this.tp; }

    @Override
    public void effetExploration(ArrayList<Joueur> joueurs) {
        System.out.println("Un tunnel a été découvert !");
    }

    @Override
    public String toString() {
        return "Tunnel";
    }
}
