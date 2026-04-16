package model;

import view.ImageLoader;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PorteuseDEau extends Joueur {
    public PorteuseDEau(String nom, Case position, int id, Color c) {
        super(nom, position, id, c);
        this.eau = 5;
    }

    @Override
    public ArrayList<Joueur> getVoisin(Desert d) {
        ArrayList<Joueur> res = super.getVoisin(d);
        for (Direction dir : Direction.values()) {
            Case caseAdj = d.getVoisin(this.getPosition(), dir);
            if (caseAdj == null) continue;
            for (Joueur j2 : d.getJoueurs()) {
                if (j2 != this && j2.getPosition().equals(caseAdj)) {
                    res.add(j2);
                }
            }
        }
        return res;
    }

    @Override
    public ImageIcon getImage() {
        return ImageLoader.AVATAR_PORTEUSEDEAU;
    }
}
