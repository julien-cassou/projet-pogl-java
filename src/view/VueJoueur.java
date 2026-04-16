package view;

import controller.Controleur;
import model.Desert;
import model.Joueur;
import model.Observer;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class VueJoueur extends JPanel implements Observer {
    private Joueur j;
    private Controleur ctrl;
    private JLabel eauAffichage;
    private JPanel cadre;
    private JButton donEau;

    public VueJoueur(Joueur j, Controleur ctrl, Desert d) {
        d.addObserver(this);
        this.j = j;
        this.ctrl = ctrl;

        this.setPreferredSize(new Dimension(280, 135));
        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        this.cadre = new JPanel(new BorderLayout(10, 0));
        this.cadre.setBackground(new Color(245, 245, 220));

        ImageIcon imgCard = j.getImage();
        Image scaledImg = imgCard.getImage().getScaledInstance(85, 80, Image.SCALE_SMOOTH);
        JLabel portrait = new JLabel(new ImageIcon(scaledImg));
        this.cadre.add(portrait, BorderLayout.WEST);

        JPanel infosTextuelles = new JPanel(new GridLayout(2, 1));
        infosTextuelles.setOpaque(false);

        JLabel nom = new JLabel(j.getNom(), SwingConstants.LEFT);
        nom.setFont(new Font("Arial", Font.BOLD, 15));

        eauAffichage = new JLabel(this.eauTexte());
        eauAffichage.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

        infosTextuelles.add(nom);
        infosTextuelles.add(eauAffichage);
        this.cadre.add(infosTextuelles, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.7;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(2, 2, 5, 2);
        this.add(this.cadre, gbc);

        this.donEau = new JButton("Donner Eau");
        this.donEau.addActionListener(e -> {
            afficherDialogueDonEau(this.j.getVoisin(this.ctrl.getModele()));
        });

        gbc.gridy = 1;
        gbc.weighty = 0.3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 2, 2, 2);
        this.add(donEau, gbc);

        update();
    }

    private String eauTexte() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < j.getEau(); i++) sb.append("💧");
        for (int i = j.getEau(); i < Joueur.EAU_MAX; i++) sb.append("🔥");
        return sb.toString();
    }

    private void afficherDialogueDonEau(ArrayList<Joueur> joueurs) {
        if (joueurs.isEmpty()) return;

        String[] nomsJoueurs = new String[joueurs.size()];
        for (int i = 0; i < joueurs.size(); i++) {
            nomsJoueurs[i] = joueurs.get(i).getNom();
        }
        int joueurChoisi = JOptionPane.showOptionDialog(
                null,
                "À quel joueur donner de l'eau ?",
                "Destinataire",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                nomsJoueurs,
                nomsJoueurs[0]
        );

        if (joueurChoisi < 0) return;

        this.ctrl.ordonnerDonEau(this.j.getId(), joueurs.get(joueurChoisi).getId(), 1);
    }

    @Override
    public void update() {
        if (eauAffichage != null) {
            eauAffichage.setText(eauTexte());
        }
        if (this.cadre != null) {
            if (ctrl.getIdJoueur() == j.getId()) {
                this.cadre.setBorder(BorderFactory.createLineBorder(j.getColor(), 4));
            } else {
                this.cadre.setBorder(BorderFactory.createLineBorder(new Color(100, 80, 60), 3));
            }
        }
        ArrayList<Joueur> voisins = j.getVoisin(ctrl.getModele());
        if (this.donEau != null) {
            this.donEau.setEnabled(j.getEau() > 0 && !voisins.isEmpty());
        }
        this.revalidate();
        this.repaint();
    }
}