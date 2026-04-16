package view;

import controller.Controleur;
import model.*;

import javax.swing.*;
import java.awt.*;

public class VueCommande extends JPanel implements Observer {
    private Controleur ctrl;
    private JButton boutonTunnel;
    private JButton boutonRamasser;
    private JButton hGauche, hDroite, bGauche, bDroite;

    public VueCommande(Desert d, Controleur ctrl) {
        this.ctrl = ctrl;
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        this.setLayout(new BorderLayout());
        d.addObserver(this);

        // bouton de direction
        JPanel fleches = new JPanel(new GridLayout(3, 3, 5, 5));
        fleches.setPreferredSize(new Dimension(250, 80));

        JButton haut = new JButton("↑");
        JButton bas = new JButton("↓");
        JButton gauche = new JButton("←");
        JButton droite = new JButton("→");
        this.hGauche = new JButton("↖");
        this.hDroite = new JButton("↗");
        this.bGauche = new JButton("↙");
        this.bDroite = new JButton("↘");

        // Les flèches font soit un déplacement, soit un creusage
        // selon le mode courant du contrôleur
        haut.addActionListener(e -> ctrl.ordonnerAction(Direction.HAUT));
        bas.addActionListener(e -> ctrl.ordonnerAction(Direction.BAS));
        gauche.addActionListener(e -> ctrl.ordonnerAction(Direction.GAUCHE));
        droite.addActionListener(e -> ctrl.ordonnerAction(Direction.DROITE));
        hGauche.addActionListener(e -> ctrl.ordonnerAction(Direction.HAUT_GAUCHE));
        hDroite.addActionListener(e -> ctrl.ordonnerAction(Direction.HAUT_DROIT));
        bGauche.addActionListener(e -> ctrl.ordonnerAction(Direction.BAS_GAUCHE));
        bDroite.addActionListener(e -> ctrl.ordonnerAction(Direction.BAS_DROIT));

        fleches.add(hGauche); fleches.add(haut); fleches.add(hDroite);
        fleches.add(gauche); fleches.add(new JButton("")); fleches.add(droite);
        fleches.add(bGauche); fleches.add(bas); fleches.add(bDroite);

        JPanel conteneurFleches = new JPanel(new FlowLayout(FlowLayout.CENTER));
        conteneurFleches.add(fleches);

        //mode creuser
        JButton boutonMode = new JButton("Mode creuser : Désactivé");
        JButton boutonIci = new JButton("Creuser sur la tuile");

        boutonMode.addActionListener(e -> {
            ctrl.basculerModeCreuser();

            if (ctrl.estModeCreuser()) {
                boutonMode.setText("Mode creuser : Activé");
            } else {
                boutonMode.setText("Mode creuser : Désactivé");
            }
        });

        boutonIci.addActionListener(e -> {
            if (ctrl.estModeCreuser()) {
                ctrl.ordonnerCreuserIci();
            }
        });

        //Exploration
        JButton boutonExplorer = new JButton("Explorer");
        boutonExplorer.addActionListener(e -> ctrl.ordonnerExplorer());

        //Tunnel
        this.boutonTunnel = new JButton("Prendre tunnel");
        this.boutonTunnel.addActionListener(e -> ctrl.ordonnerTunnel());
        this.boutonTunnel.setVisible(false);

        // Ramassage
        this.boutonRamasser = new JButton("Ramasser");
        this.boutonRamasser.addActionListener(e -> {
            this.ctrl.ordonnerRamassage();
        });
        this.boutonRamasser.setVisible(false);

        JPanel conteneurMode = new JPanel(new FlowLayout(FlowLayout.CENTER));
        conteneurMode.add(boutonMode);
        conteneurMode.add(boutonIci);
        conteneurMode.add(boutonExplorer);
        conteneurMode.add(this.boutonTunnel);
        conteneurMode.add(this.boutonRamasser);

        //  mode + flèches
        JPanel centre = new JPanel(new BorderLayout());
        centre.add(conteneurMode, BorderLayout.NORTH);
        centre.add(conteneurFleches, BorderLayout.CENTER);

        // fin de tour
        JButton finTour = new JButton("Fin de Tour");
        finTour.setPreferredSize(new Dimension(150, 40));
        finTour.addActionListener(e -> ctrl.finDeTour());

        JPanel conteneurFin = new JPanel(new FlowLayout(FlowLayout.CENTER));
        conteneurFin.add(finTour);

        //Ajout à la vue
        this.add(centre, BorderLayout.CENTER);
        this.add(conteneurFin, BorderLayout.SOUTH);
    }


    @Override
    public void update() {
        Joueur joueurActuel = ctrl.getModele().getJoueurs().get(ctrl.getIdJoueur() - 1);
        Case position = joueurActuel.getPosition();

        boolean estExplo = position.estExploree();
        boolean afficherTunnel = position instanceof CaseTunnel && estExplo;

        this.boutonTunnel.setVisible(afficherTunnel);
        this.boutonRamasser.setVisible(estExplo);

        boolean peutDiag = joueurActuel.peutActionDiag();
        this.hGauche.setEnabled(peutDiag);
        this.hDroite.setEnabled(peutDiag);
        this.bGauche.setEnabled(peutDiag);
        this.bDroite.setEnabled(peutDiag);

        this.revalidate();
        this.repaint();
    }
}