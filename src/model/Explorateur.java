package model;

import view.ImageLoader;

import javax.swing.*;
import java.awt.*;

public class Explorateur extends Joueur {
    public Explorateur(String nom,  Case position, int id, Color c) {
        super(nom, position, id, c);
    }

    @Override
    public boolean peutActionDiag() { return true; }

    @Override
    public ImageIcon getImage() {
        return ImageLoader.AVATAR_EXPLORATEUR;
    }
}
