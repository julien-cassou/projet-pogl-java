package view;

import controller.Controleur;
import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class VueDesert extends JPanel implements Observer {
    private Desert modele;
    private Controleur ctrl;

    public VueDesert(Desert d, Controleur ctrl) {
        this.modele = d;
        this.ctrl = ctrl;
        this.modele.addObserver(this);

        this.setPreferredSize(new Dimension(500, 500));

        this.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                gestionClic(e.getX(), e.getY());
            }
        });
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // On fait un cast pour modifier plus tard l'épaisseur des traits.
        Graphics2D g2d = (Graphics2D) g;
        Stroke oldStroke = g2d.getStroke();

        int marge = 5;
        int tailleDisponible = Math.min(getWidth(), getHeight()) - (marge * 2);
        int tailleCase = tailleDisponible / Desert.TAILLE;

        int offsetX = (getWidth() - (tailleCase * Desert.TAILLE)) / 2;
        int offsetY = (getHeight() - (tailleCase * Desert.TAILLE)) / 2;

        for (int i = 0; i < Desert.TAILLE; i++) {
            for (int j = 0; j < Desert.TAILLE; j++) {
                int posX = offsetX + i * tailleCase;
                int posY = offsetY + j * tailleCase;

                Case c = modele.getCase(i, j);
                ImageIcon img = null;
                if (c instanceof CaseOasis || c instanceof CaseMirage) img = ImageLoader.CASE_OASIS;
                else if (c.estOeil()) {
                    img = ImageLoader.CASE_OEIL;
                } else if (c.estExploree()) {
                    if (c instanceof CaseTunnel) img = ImageLoader.CASE_TUNNEL;
                    else if (c instanceof CaseCrash) img = ImageLoader.CASE_CRASH;
                    else if (c instanceof CasePiste) img = ImageLoader.CASE_PISTE;
                    else if (c instanceof CaseIndice) {
                        if(((CaseIndice) c).getPiece().equals(Piece.BOUSSOLE)) {
                            if (((CaseIndice) c).estLigne()) img = ImageLoader.INDICE_LIGNE_BOUSSOLE;
                            else img = ImageLoader.INDICE_COL_BOUSSOLE;
                        }
                        else if(((CaseIndice) c).getPiece().equals(Piece.CRISTAL)) {
                            if (((CaseIndice) c).estLigne()) img = ImageLoader.INDICE_LIGNE_CRISTAL;
                            else img = ImageLoader.INDICE_COL_CRISTAL;
                        }
                        else if(((CaseIndice) c).getPiece().equals(Piece.GYROSCOPE)) {
                            if (((CaseIndice) c).estLigne()) img = ImageLoader.INDICE_LIGNE_GYRO;
                            else img = ImageLoader.INDICE_COL_GYRO;
                        }
                        else {
                            if (((CaseIndice) c).estLigne()) img = ImageLoader.INDICE_LIGNE_PROP;
                            else img = ImageLoader.INDICE_COL_PROP;
                        }
                    }

                    else {
                        img = ImageLoader.CASE_BASE;
                    }
                } else {
                    img = ImageLoader.CASE_NONEXPLOREE;
                }

                if (img != null) {
                    g2d.drawImage(img.getImage(), posX, posY, tailleCase, tailleCase, null);
                }
                if ((c instanceof CaseOasis || c instanceof CaseMirage) && c.estExploree()) {
                    g2d.setColor(Color.YELLOW);
                    g2d.setStroke(new BasicStroke(4.0f));
                }
                else {
                    g2d.setColor(Color.BLACK);
                    g2d.setStroke(oldStroke);
                }
                g2d.drawRect(posX, posY, tailleCase, tailleCase);

                g2d.setStroke(oldStroke);
                // Dessin du Losange sable
                int sable = c.getNiveauSable();
                if (sable == 0) g2d.setColor(Color.LIGHT_GRAY);
                else if (sable == 1) g2d.setColor(Color.YELLOW);
                else g2d.setColor(Color.ORANGE);

                if (sable > 0) {
                    int cx = posX + tailleCase / 2;
                    int cy = posY + tailleCase / 2;
                    int taille = tailleCase / 3;

                    int[] xPoints = {
                            cx,                    // Sommet haut
                            cx + taille,          // Sommet droit
                            cx,                    // Sommet bas
                            cx - taille           // Sommet gauche
                    };

                    int[] yPoints = {
                            cy - taille,          // Sommet haut
                            cy,                    // Sommet droit
                            cy + taille,          // Sommet bas
                            cy                     // Sommet gauche
                    };

                    g2d.fillPolygon(xPoints, yPoints, 4);
                    g2d.setColor(Color.BLACK);
                    g2d.drawPolygon(xPoints, yPoints, 4);
                }

                ArrayList<Joueur> estDansCase = new ArrayList<>();
                for(Joueur joueur : this.modele.getJoueurs()) {
                    if (joueur.getPosition().equals(c)) {
                        estDansCase.add(joueur);
                    }
                }

                int[][] coins = {
                        {tailleCase/4,   tailleCase/4},
                        {3*tailleCase/4, tailleCase/4},
                        {tailleCase/4,   3*tailleCase/4},
                        {3*tailleCase/4, 3*tailleCase/4}
                };

                int rayon = tailleCase / 6;

                if (estDansCase.size() == 1) {
                    int cx = posX + tailleCase/2 - rayon/2;
                    int cy = posY + tailleCase/2 - rayon/2;
                    g2d.setColor(estDansCase.getFirst().getColor());
                    g2d.fillOval(cx, cy, rayon, rayon);
                    g2d.setColor(Color.BLACK);
                    g2d.drawOval(cx, cy, rayon, rayon);
                } else {
                    for (int k = 0; k < estDansCase.size(); k++) {
                        int cx = posX + coins[k][0] - rayon/2;
                        int cy = posY + coins[k][1] - rayon/2;
                        g2d.setColor(estDansCase.get(k).getColor());
                        g2d.fillOval(cx, cy, rayon, rayon);
                        g2d.setColor(Color.BLACK);
                        g2d.drawOval(cx, cy, rayon, rayon);
                    }
                }
            }
        }
    }

    /**
     * Méthode qui gère le clic sur la grille du Desert, retourne l'instance de la Case
     * cliquée du Desert.
     * @param x mouseX à l'instant T
     * @param y mouseY à l'instant T
     */
    private void gestionClic(int x, int y) {
        int marge = 5;
        int tailleDisponible = Math.min(getWidth(), getHeight()) - (marge * 2);
        int tailleCase = tailleDisponible / Desert.TAILLE;
        int offsetX = (getWidth() - (tailleCase * Desert.TAILLE)) / 2;
        int offsetY = (getHeight() - (tailleCase * Desert.TAILLE)) / 2;

        // Calcul des indices i (colonne) et j (ligne)
        int i = (x - offsetX) / tailleCase;
        int j = (y - offsetY) / tailleCase;

        // Vérification que le clic est bien dans la grille
        if (i >= 0 && i < Desert.TAILLE && j >= 0 && j < Desert.TAILLE) {
            Case caseCible = modele.getCase(i, j);

            // On envoie la case au contrôleur
            ctrl.traiterClicCase(caseCible);
        }
    }

    @Override
    public void update() {
        this.repaint();
    }
}
