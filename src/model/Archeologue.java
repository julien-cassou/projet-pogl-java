package model;

import view.ImageLoader;

import javax.swing.*;
import java.awt.*;

public class Archeologue extends Joueur {
    public Archeologue(String nom,  Case position, int id, Color c) {
        super(nom, position, id, c);
    }

    @Override
    public int getSableAEnlever() { return 2; }

    @Override
    public ImageIcon getImage() {
        return ImageLoader.AVATAR_ARCHEOLOGUE;
    }
}
