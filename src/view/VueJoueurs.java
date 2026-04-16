package view;

import javax.swing.*;
import java.awt.*;

public class VueJoueurs extends JPanel {
    private final JPanel slotHaut;
    private final JPanel slotBas;

    public VueJoueurs() {
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);

        this.slotHaut = new JPanel(new BorderLayout());
        this.slotBas = new JPanel(new BorderLayout());

        this.slotHaut.setOpaque(false);
        this.slotBas.setOpaque(false);

        this.add(slotHaut);
        this.add(slotBas);
    }

    /**
     * Méthode permettant d'ajouter une vueJoueur à notre vueJoueurs seulement si les slots sont vides
     * @param vj vueJoueur
     */
    public void addJoueur(VueJoueur vj, VueEquipement veq) {
        // VueEquipement dans un JScrollPane pour absorber le débordement
        JScrollPane scroll = new JScrollPane(veq,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        if (this.slotHaut.getComponentCount() == 0) {
            this.slotHaut.add(vj, BorderLayout.NORTH);
            this.slotHaut.add(scroll, BorderLayout.CENTER);
        } else if (this.slotBas.getComponentCount() == 0) {
            this.slotBas.add(vj, BorderLayout.NORTH);
            this.slotBas.add(scroll, BorderLayout.CENTER);
        }

        this.revalidate();
        this.repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
