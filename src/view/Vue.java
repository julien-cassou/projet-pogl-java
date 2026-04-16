package view;

import controller.Controleur;
import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Vue extends JFrame {
    private int nbJoueurs = 0;
    ArrayList<Color> colors;
    private ArrayList<String> roles = new ArrayList<>();
    Desert model;

    public Vue(Desert d) {
        Controleur ctrl = new Controleur(d, 0);
        this.model = d;
        this.roles.add("Explorateur"); this.roles.add("PorteuseDEau");
        this.roles.add("Archeologue"); this.roles.add("JoueurNone");

        this.setTitle("Le Désert Interdit");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout());
        colors = new ArrayList<>();
        colors.add(Color.RED); colors.add(Color.BLUE); colors.add(Color.GREEN); colors.add(Color.CYAN);

        CardLayout menu = new CardLayout();
        JPanel conteneur = new JPanel(menu);

        // Accueil
        ImageIcon background = new ImageIcon("ressources/desert_background.png");

        // Panel pour l'image en fond
        JPanel accueil = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(background.getImage(), 0, -60, getWidth(), getHeight() + 60, this);            }
        };

        // Boutons invisibles
        JButton ajouterJoueur = new JButton("Ajouter un Joueur");
        JButton lancer = new JButton("Lancer");

        // boutons invisibles
        for (JButton b : new JButton[]{ajouterJoueur, lancer}) {
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setForeground(new Color(0, 0, 0, 0)); // texte invisible
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        // positions approximatives à ajuster
        ajouterJoueur.setBounds(420, 300, 660, 120);
        lancer.setBounds(420, 510, 660, 120);

        accueil.add(ajouterJoueur);
        accueil.add(lancer);

        lancer.setEnabled(false);

        ajouterJoueur.setPreferredSize(new Dimension(400, 100));
        lancer.setPreferredSize(new Dimension(400, 100));

        // Jeu
        JPanel jeu = new JPanel(new BorderLayout());


        VueControleur vCtrl = new VueControleur(d, ctrl);
        jeu.add(vCtrl, BorderLayout.NORTH);

        VueJoueurs vJ1 = new VueJoueurs();
        VueJoueurs vJ2 = new VueJoueurs();

        vJ1.setPreferredSize(new Dimension(420, 0));
        vJ2.setPreferredSize(new Dimension(420, 0));

        ajouterJoueur.addActionListener((e -> {
            if (nbJoueurs >= 4) return;
            String nom = JOptionPane.showInputDialog(this, "Nom du joueur " + (nbJoueurs + 1) + " :");
            if (nom == null || nom.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Il faut donner un nom au joueur !");
                return;
            }
            Joueur j = creerJoueurRandom(nom, nbJoueurs);
            d.addJoueur(j);
            VueJoueur player = new VueJoueur(j, ctrl, d);
            VueEquipement eq = new VueEquipement(d, j, ctrl);
            nbJoueurs++;

            if(nbJoueurs <= 2) vJ1.addJoueur(player, eq);
            else vJ2.addJoueur(player, eq);

            if (nbJoueurs >= 4) ajouterJoueur.setEnabled(false);
            lancer.setEnabled(true);

            ctrl.ajouteJoueur();
        }));

        lancer.addActionListener(e -> menu.show(conteneur, "jeu"));

        VueDesert vue = new VueDesert(d, ctrl);
        JPanel centrage = new JPanel(new BorderLayout());
        centrage.setBackground(new Color(220, 220, 220));


        centrage.add(vJ1, BorderLayout.WEST);
        centrage.add(vue, BorderLayout.CENTER);
        centrage.add(vJ2, BorderLayout.EAST);

        jeu.add(centrage, BorderLayout.CENTER);


        VueCommande vCommande = new VueCommande(d, ctrl);
        jeu.add(vCommande, BorderLayout.SOUTH);

        conteneur.add(accueil, "accueil");
        conteneur.add(jeu, "jeu");
        this.add(conteneur);
        this.pack();

        this.setExtendedState(JFrame.MAXIMIZED_BOTH); // Ceci permet d'ouvrir l'app en pleine écran au lancement
        this.setVisible(true);
    }

    private Joueur creerJoueurRandom(String nom, int id) {
        String role = roles.remove((int)(Math.random() * roles.size()));
        Color c = colors.get(id);
        Case spawn =  model.getZoneCrash();
        return switch(role) {
            case "Explorateur" -> new Explorateur(nom, spawn, id + 1, c);
            case "PorteuseDEau" -> new PorteuseDEau(nom, spawn, id + 1, c);
            case "Archeologue" -> new Archeologue(nom, spawn, id + 1, c);
            case "JoueurNone" -> new JoueurNone(nom, spawn, id + 1, c);
            default -> new JoueurNone(nom, spawn, id + 1, c);
        };
    }
}


