package view;

import model.Desert;
import model.Observer;
import model.Piece;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class VueInventaire extends JPanel implements Observer {
    private Desert modele;
    private JLabel[] pieces;
    private static final Piece[] ORDRE = {
            Piece.GYROSCOPE, Piece.BOUSSOLE, Piece.CRISTAL, Piece.PROPULSEUR
    };

    public VueInventaire(Desert d) {
        this.pieces = new JLabel[4];
        this.modele = d;
        this.modele.addObserver(this);
        this.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 4));
        this.setOpaque(false);

        for (int i = 0; i < 4; i++) {
            ImageIcon icone = new ImageIcon(getClass().getResource("/" + nomFichier(ORDRE[i])));
            Image redimension = icone.getImage().getScaledInstance(50, 50, Image.SCALE_DEFAULT);
            icone = new ImageIcon(redimension);
            this.pieces[i] = new JLabel(icone);
            this.pieces[i].setOpaque(true);
            this.pieces[i].setBackground(Color.cyan);
            this.pieces[i].setBorder(BorderFactory.createLineBorder(Color.RED, 4));
            this.add(this.pieces[i]);
        }
        update();
    }

    private String nomFichier(Piece p) {
        return switch(p) {
            case GYROSCOPE -> "gyroscope.png";
            case BOUSSOLE -> "boussole.png";
            case CRISTAL -> "cristal.png";
            case PROPULSEUR -> "propulseur.png";
        };
    }

    @Override
    public void update() {
        ArrayList<Piece> inv = modele.getInventairePiece();
        for (int i = 0; i < 4 ; i++) {
            if (inv.contains(ORDRE[i])) {
                this.pieces[i].setBorder(BorderFactory.createLineBorder(Color.GREEN, 4));
            }
        }
        this.repaint();
    }
}
