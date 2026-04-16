package view;

import controller.Controleur;
import model.Desert;
import model.Observer;

import javax.swing.*;
import java.awt.*;

public class VueControleur extends JPanel implements Observer {
    private Controleur ctrl;
    private JLabel infos;

    public VueControleur(Desert d, Controleur ctrl) {
        this.ctrl = ctrl;
        d.addObserver(this);
        this.setLayout(new BorderLayout());
        this.infos = new JLabel();
        this.updateInfos();
        this.add(infos, BorderLayout.CENTER);
        this.add(new VueInventaire(d), BorderLayout.EAST);
        this.add(new JLabel(""), BorderLayout.WEST);
    }

    private void updateInfos() {
        this.infos.setText("Niveau Tempête : " + ctrl.getModele().getForceTempete() +
                " | Sable Total : " + ctrl.getModele().sableTot() +
                " | Actions restantes : " + ctrl.getNbActions());
    }

    @Override
    public void update() {
        updateInfos();
        this.repaint();
    }
}