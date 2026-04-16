package view;

import controller.Controleur;
import model.*;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.ArrayList;

public class VueEquipement extends JPanel implements Observer {
    private Desert modele;
    private Joueur j;
    private Controleur ctrl;

    private static ImageIcon BLASTER_IMG_SMOOTH;
    private static ImageIcon JETPACK_IMG_SMOOTH;
    private static ImageIcon VISION_IMG_SMOOTH;
    private static ImageIcon BOUCLIER_IMG_SMOOTH;
    private static int TAILLE;

    public VueEquipement(Desert d, Joueur j, Controleur ctrl) {
        this.modele = d;
        this.j = j;
        this.ctrl = ctrl;
        this.modele.addObserver(this);
        this.setLayout(new GridLayout(0, 5, 4, 4));
        this.setOpaque(false);
        this.setBorder(new MatteBorder(2, 0, 2, 0, new Color(91, 36, 27)));

        TAILLE = 60;
        if (this.getWidth() > 0) {
            TAILLE = Math.max(40, (this.getWidth() - 20) / 5);
        }
        BLASTER_IMG_SMOOTH = ImageLoader.redimensionner(ImageLoader.BLASTER_IMG, TAILLE);
        JETPACK_IMG_SMOOTH = ImageLoader.redimensionner(ImageLoader.JETPACK_IMG, TAILLE);
        VISION_IMG_SMOOTH = ImageLoader.redimensionner(ImageLoader.VISION_IMG, TAILLE);
        BOUCLIER_IMG_SMOOTH = ImageLoader.redimensionner(ImageLoader.BOUCLIER_IMG, TAILLE);
        update();
    }

    @Override
    public void update() {
        this.removeAll();
        int i = 0;

        for (Equipement e : this.j.getEquipements()) {
            ImageIcon img = null;
            final int index = i;
            final Controleur.ModeSelection mode;

            if (e instanceof EquipementJetpack) {
                img = JETPACK_IMG_SMOOTH;
                mode = Controleur.ModeSelection.JETPACK;
            } else if (e instanceof EquipementBlaster) {
                img = BLASTER_IMG_SMOOTH;
                mode = Controleur.ModeSelection.BLASTER;
            } else if (e instanceof EquipementVision) {
                img = VISION_IMG_SMOOTH;
                mode = Controleur.ModeSelection.VISION;
            } else {
                img = BOUCLIER_IMG_SMOOTH;
                mode = null;
            }

            JButton buttonEquipement = new JButton(img);
            buttonEquipement.setPreferredSize(new Dimension(TAILLE, TAILLE));
            buttonEquipement.setContentAreaFilled(false);

            if(ctrl.getModeSelection() == mode) {
                buttonEquipement.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
            }

            if (mode != null) {
                buttonEquipement.addActionListener(k -> {
                    if (this.j.getId() == ctrl.getIdJoueur()) {
                        ctrl.activerModeSelection(mode, index);
                    }
                });
            }
            else buttonEquipement.addActionListener(k -> {
                if (this.j.getId() == ctrl.getIdJoueur()) {
                    ctrl.ordonnerUtilisationBouclierSolaire(index);
                }
            });
            this.add(buttonEquipement);
            i++;
        }

        // Ajouter un bouton "Donner" si le joueur est le joueur courant
        if (this.j.getId() == ctrl.getIdJoueur()) {
            ArrayList<Joueur> joueursPresents = getJoueursPresents();
            if (!joueursPresents.isEmpty()) {
                JButton buttonDonner = new JButton("Donner");
                buttonDonner.setPreferredSize(new Dimension(TAILLE, TAILLE));
                buttonDonner.addActionListener(e -> afficherDialogueDon(joueursPresents));
                this.add(buttonDonner);
            }
        }

        this.revalidate();
        this.repaint();
    }

    /**
     * Obtient la liste des autres joueurs présents sur la même case
     */
    private ArrayList<Joueur> getJoueursPresents() {
        ArrayList<Joueur> res = new ArrayList<>();
        for (Joueur joueur : this.modele.getJoueurs()) {
            if (joueur != this.j && joueur.getPosition().equals(this.j.getPosition())) {
                res.add(joueur);
            }
        }
        return res;
    }

    /**
     * Affiche un dialogue pour sélectionner un équipement à donner et à quel joueur
     */
    private void afficherDialogueDon(ArrayList<Joueur> joueursPresents) {
        // Créer une liste des équipements avec description
        String[] equipements = new String[j.getEquipements().size()];
        for (int i = 0; i < this.j.getEquipements().size(); i++) {
            Equipement e = this.j.getEquipements().get(i);
            equipements[i] = i + 1 + " - " + getNomEquipement(e);
        }

        if (equipements.length == 0) {
            JOptionPane.showMessageDialog(null, "Vous n'avez aucun équipement à donner !");
            return;
        }

        int equipementChoisi = JOptionPane.showOptionDialog(
                null,
                "Quel équipement donner ?",
                "Don d'équipement",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                equipements,
                equipements[0]
        );

        if (equipementChoisi < 0)  return;

        // Sélectionner le joueur
        String[] nomsJoueurs = joueursPresents.stream()
                .map(Joueur::getNom)
                .toArray(String[]::new);

        int joueurChoisi = JOptionPane.showOptionDialog(
                null,
                "À quel joueur donner cet équipement ?",
                "Destinataire",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                nomsJoueurs,
                nomsJoueurs[0]
        );

        if (joueurChoisi < 0) return;

        // Trouver l'id du joueur choisi
        int idJoueurReceveur = 0;
        for (Joueur j : joueursPresents) {
            if (j.getNom().equals(nomsJoueurs[joueurChoisi])) {
                idJoueurReceveur = j.getId();
                break;
            }
        }

        this.ctrl.ordonnerDonEquipement(equipementChoisi, idJoueurReceveur);
    }

    /**
     * Retourne le nom lisible d'un équipement
     */
    private String getNomEquipement(Equipement e) {
        if (e instanceof EquipementJetpack) return "Jetpack";
        if (e instanceof EquipementBlaster) return "Blaster";
        if (e instanceof EquipementVision) return "Vision";
        if (e instanceof EquipementBouclierSolaire) return "Bouclier Solaire";
        return "Équipement";
    }
}
