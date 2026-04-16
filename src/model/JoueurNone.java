package model;

import view.ImageLoader;

import javax.swing.*;
import java.awt.*;

public class JoueurNone extends Joueur {
    public JoueurNone(String nom, Case position, int id, Color c) {
        super(nom, position, id, c);
    }

    @Override
    public ImageIcon getImage() {
        return ImageLoader.AVATAR_SURVIVANT;
    }
}
