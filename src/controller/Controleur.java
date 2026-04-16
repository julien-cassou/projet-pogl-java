package controller;

import model.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Controleur {
    private Desert modele;
    private int nbActions = 4;
    private int idJoueur = 1;
    private int MAX_JOUEUR;
    private boolean modeCreuser = false;
    private boolean partieTerminee = false;

    public enum ModeSelection {NORMAL, BLASTER, JETPACK, VISION}

    private ModeSelection modeSelection = ModeSelection.NORMAL;
    private int indiceEnAttente = -1;

    public Controleur(Desert d, int max) {
        this.modele = d;
        this.MAX_JOUEUR = max;
    }

    /**
     * Méthode utilisé par la Vue, elle donne l'ordre d'un déplacement au controleur,
     * qui va ainsi déplacer le joueur selon la direction donné, et faire en sorte que cela s'affiche aussi.
     *
     * @param dir la direction vers laquelle le joueur va se déplacer (si possible).
     */
    public void ordonnerDeplacement(Direction dir) {
        if (nbActions > 0) {
            if (!this.modele.getJoueurs().get(this.idJoueur - 1).peutActionDiag() && dir.estDiag()) {
                return;
            }
            // On demande au modèle de déplacer le joueur
            boolean success = modele.deplacerJoueur(this.idJoueur, dir);
            if (success) {
                nbActions--;
            }
        }

        modele.notifyObservers();
    }

    public void finDeTour() {
        this.resetMode(); // On est obliger de reset en cas de mauvais clic sur un Equipement
        if (this.partieTerminee) {
            this.nbActions = 0;
            modele.notifyObservers();
            return;
        }
        this.nbActions = 4;
        this.idJoueur++;
        if (this.idJoueur > this.MAX_JOUEUR) this.idJoueur = 1;

        int nbCartes = modele.getForceTempete();
        if (nbCartes == 7) {
            return;
        }
        for (int i = 0; i < nbCartes; i++) {
            modele.declencherTempete();
            modele.notifyObservers();
        }

        // Vérification de la défaite
        int etat = modele.estPerdu();
        if (etat == 1) {
            this.partieTerminee = true;
            JOptionPane.showMessageDialog(null, "GAME OVER - Tempête surpuissante !");
        }
        if (etat == 2) {
            this.partieTerminee = true;
            JOptionPane.showMessageDialog(null, "GAME OVER - Il y a trop de sable !");
        }
        if (etat == 3) {
            this.partieTerminee = true;
            JOptionPane.showMessageDialog(null, "GAME OVER - Un joueur à fondu !");
        }
        if (modele.estGagne()) {
            this.partieTerminee = true;
            JOptionPane.showMessageDialog(null, "Vous avez gagné, BRAVO !");
        }
        if (this.partieTerminee) {
            this.nbActions = 0;
            modele.notifyObservers();
            return;
        }

        modele.notifyObservers();
    }

    public void ajouteJoueur() {
        MAX_JOUEUR++;
    }

    // Getters
    public int getNbActions() {
        return this.nbActions;
    }

    public int getIdJoueur() {
        return this.idJoueur;
    }

    public Desert getModele() {
        return this.modele;
    }

    public ModeSelection getModeSelection() {
        return modeSelection;
    }

    /**
     * Bascule entre le mode déplacement et le mode creuser.
     */
    public void basculerModeCreuser() {
        this.modeCreuser = !this.modeCreuser;
        modele.notifyObservers();
    }

    /**
     * Indique si le contrôleur est actuellement en mode creuser.
     *
     * @return true si le mode creuser est activé, false sinon
     */
    public boolean estModeCreuser() {
        return modeCreuser;
    }

    /**
     * Exécute l'action directionnelle correspondant au mode courant.
     * En mode normal : déplacement.
     * En mode creuser : dessablage d'une case voisine.
     *
     * @param dir la direction choisie
     */
    public void ordonnerAction(Direction dir) {
        if (this.modeSelection != ModeSelection.NORMAL) {
            JOptionPane.showMessageDialog(null, "Vous devez d'abord cliquer sur une Case pour utiliser votre Carte !");
            return;
        }
        if (modeCreuser) {
            ordonnerCreuser(dir);
        } else {
            ordonnerDeplacement(dir);
        }

        modele.notifyObservers();
    }

    /**
     * Ordonne au joueur courant de creuser sur sa case actuelle.
     * Une action n'est consommée que si le creusage réussit.
     */
    public void ordonnerCreuserIci() {
        if (this.modeSelection != ModeSelection.NORMAL) {
            JOptionPane.showMessageDialog(null, "Vous devez d'abord cliquer sur une Case pour utiliser votre Carte !");
            return;
        }
        if (nbActions > 0) {
            boolean success = modele.creuserIci(this.idJoueur);
            if (success) {
                nbActions--;
            }
        }

        modele.notifyObservers();
    }

    /**
     * Ordonne au joueur courant de creuser sur une case adjacente.
     * Une action n'est consommée que si le creusage réussit.
     *
     * @param dir la direction de la case à creuser
     */
    public void ordonnerCreuser(Direction dir) {
        if (this.modeSelection != ModeSelection.NORMAL) {
            JOptionPane.showMessageDialog(null, "Vous devez d'abord cliquer sur une Case pour utiliser votre Carte !");
            return;
        }
        if (nbActions > 0) {
            if (!this.modele.getJoueurs().get(this.idJoueur - 1).peutActionDiag() && dir.estDiag()) {
                return;
            }
            boolean success = modele.creuserVoisin(this.idJoueur, dir);
            if (success) {
                nbActions--;
            }
        }

        modele.notifyObservers();
    }

    /**
     * Ordonne au joueur courant d'explorer la case sur laquelle il se trouve.
     * Une action n'est consommée que si l'exploration réussit.
     */
    public void ordonnerExplorer() {
        if (this.modeSelection != ModeSelection.NORMAL) {
            JOptionPane.showMessageDialog(null, "Vous devez d'abord cliquer sur une Case pour utiliser votre Carte !");
            return;
        }
        if (nbActions > 0) {
            boolean success = modele.explorerCase(this.idJoueur);
            if (success) {
                nbActions--;
            }
        }

        modele.notifyObservers();
    }


    /**
     * Ordonne au joueur courant de prendre un tunnel.
     * Une action n'est consommée que si le déplacement réussit.
     */
    public void ordonnerTunnel() {
        if (this.modeSelection != ModeSelection.NORMAL) {
            JOptionPane.showMessageDialog(null, "Vous devez d'abord cliquer sur une Case pour utiliser votre Carte !");
            return;
        }

        if (nbActions > 0) {
            boolean succes = modele.deplacerParTunnel(this.idJoueur);
            if (succes) {
                nbActions--;
                System.out.println("Actions restantes : " + nbActions);
            }
        }


        modele.notifyObservers();
    }

    /**
     * Méthode qui permet d'ordonner au model le ramassage d'une Piece,
     * calcul en fonction de la position du joueur actuel si il se trouve une pièce là où le joueur est,
     * si oui, alors elle est ajouté à l'inventaire gloabl !
     */
    public void ordonnerRamassage() {
        if (this.modeSelection != ModeSelection.NORMAL) {
            JOptionPane.showMessageDialog(null, "Vous devez d'abord cliquer sur une Case pour utiliser votre Carte !");
            return;
        }

        if (nbActions > 0) {
            Joueur j = this.modele.getJoueurs().get(this.idJoueur - 1);
            int[] pos = new int[]{j.getPosition().getX(), j.getPosition().getY()};
            Piece piece = this.modele.rammassageAux(pos);
            if (piece == null) {
                JOptionPane.showMessageDialog(null, "Oups, il n'y a aucune pièce ici, " +
                        "réesayer !");
                return;
            }
            JOptionPane.showMessageDialog(null, "BRAVO ! Vous avez récupéré le " + piece + " !");
            nbActions--;

            modele.notifyObservers();
        }
    }

    /**
     * Méthode utilisé pour faire usage du blaster d'un joueur sur une Case choisis au préalable
     *
     * @param indice de l'Equipement utilisé dans le tableau d'Equipement du joueur actuel.
     * @param cible  la Case que l'on souhaite vider de son sable.
     */
    public void ordonnerUtilisationBlaster(int indice, Case cible) {
        Joueur j = this.modele.getJoueurs().get(this.idJoueur - 1);
        Equipement blaster = j.getEquipements().get(indice);

        if (indice < 0 || indice >= j.getEquipements().size()) {
            resetMode();
            return;
        }
        if (!(blaster instanceof EquipementBlaster)) {
            JOptionPane.showMessageDialog(null, "Oups, vous ne pouvez pas faire cela...");
            return;
        } else {
            if (blaster.utiliserBlaster(this.modele, cible)) {
                j.retirerEquipement(blaster);
                Card c = new Card(Card.TypeCarte.EQUIPEMENT_BLASTER);
                this.modele.getDeckEquipement().addCard(c);
                this.modele.notifyObservers();
                return;
            }
            JOptionPane.showMessageDialog(null, "Erreur, veuillez réassayer sur une autre Case");
        }
    }

    /**
     * Méthode qui permet d'ordonner l'utilisation d'une carte Bouclier Solaire du joueur actuel.
     *
     * @param indice de l'Equipement utilisé dans le tableau d'Equipement du joueur actuel.
     */
    public void ordonnerUtilisationBouclierSolaire(int indice) {
        Joueur j = this.modele.getJoueurs().get(this.idJoueur - 1);
        Equipement bouclier = j.getEquipements().get(indice);

        if (indice < 0 || indice >= j.getEquipements().size()) {
            resetMode();
            return;
        }
        if (!bouclier.utiliserBouclier(j)) {
            JOptionPane.showMessageDialog(null, "Oups, vous ne pouvez pas faire cela...");
            return;
        }
        j.retirerEquipement(bouclier);
        Card c = new Card(Card.TypeCarte.EQUIPEMENT_BOUCLIER);
        this.modele.getDeckEquipement().addCard(c);
        this.modele.notifyObservers();
    }


    /**
     * Ordonne au joueur courant d'utiliser un Jetpack pour se déplacer vers une case destination.
     * Si d'autres joueurs se trouvent sur la même case que le porteur, une boîte de dialogue
     * propose de les emmener comme passager. Un seul passager peut être transporté.
     * L'équipement est retiré de l'inventaire du joueur après utilisation réussie.
     * Aucune action n'est consommée (équipement = action gratuite selon les règles).
     *
     * @param indice l'indice de l'équipement Jetpack dans l'inventaire du joueur courant
     * @param dest   la case de destination choisie par le joueur
     */
    public void ordonnerUtilisationJetpack(int indice, Case dest) {
        Joueur j = this.modele.getJoueurs().get(this.idJoueur - 1);
        Equipement jetpack = j.getEquipements().get(indice);

        if (indice < 0 || indice >= j.getEquipements().size()) {
            resetMode();
            return;
        }

        if (!(jetpack instanceof EquipementJetpack)) {
            JOptionPane.showMessageDialog(null, "Cet équipement n'est pas un Jetpack.");
            return;
        }

        Case actu = j.getPosition();
        List<Joueur> passagers = new ArrayList<>();
        for (Joueur temp : this.modele.getJoueurs()) {
            if (temp != j && temp.getPosition().equals(actu)) {
                passagers.add(temp);
            }
        }

        Joueur passager = null;

        if (!passagers.isEmpty()) {
            String[] options = new String[passagers.size() + 1];
            options[0] = "Voyager seul";
            for (int i = 0; i < passagers.size(); i++) {
                options[i + 1] = passagers.get(i).getNom();
            }
            int choix = JOptionPane.showOptionDialog(null,
                    "Emmener un passager ?", "JetPack",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, options, options[0]);
            if (choix > 0) {
                passager = passagers.get(choix - 1);
            }
        }

        if (!(jetpack.utiliserJetpack(this.modele, j, dest, passager))) {
            JOptionPane.showMessageDialog(null, "Oups, vous ne pouvez pas faire cela...");
            return;
        } else {
            j.retirerEquipement(jetpack);
            Card c = new Card(Card.TypeCarte.EQUIPEMENT_JETPACK);
            this.modele.getDeckEquipement().addCard(c);
            this.modele.notifyObservers();
        }
    }


    /**
     * Ordonne au joueur courant d'utiliser un Appareil de vision sur une case cible.
     * <p>
     * Révèle le type de la case ciblée sans l'explorer officiellement,
     * et affiche le résultat dans une boîte de dialogue.
     * L'équipement est retiré de l'inventaire après utilisation réussie.
     *
     * @param indice l'indice de l'Appareil de vision dans l'inventaire du joueur courant
     * @param cible  la case que le joueur souhaite observer
     */
    public void ordonnerUtilisationVision(int indice, Case cible) {
        Joueur j = this.modele.getJoueurs().get(this.idJoueur - 1);
        Equipement vision = j.getEquipements().get(indice);

        if (indice < 0 || indice >= j.getEquipements().size()) {
            resetMode();
            return;
        }

        String res = vision.utiliserVision(this.modele, cible);
        if (res != null) {
            JOptionPane.showMessageDialog(null, "C'est une case de type : " + res);
            j.retirerEquipement(vision);
            Card c = new Card(Card.TypeCarte.EQUIPEMENT_VISION);
            this.modele.getDeckEquipement().addCard(c);
            this.modele.notifyObservers();
            return;
        }
        JOptionPane.showMessageDialog(null, "Oups, vous ne pouvez pas faire cela...");
    }

    /**
     * Méthode qui permet d'activer un Mode de séléction
     *
     * @param mode   le mode de séléction souhaité
     * @param indice L'indice de l'Equipement du joueur actuel qui a été cliqué.
     */
    public void activerModeSelection(ModeSelection mode, int indice) {
        this.modeSelection = mode;
        this.indiceEnAttente = indice;
        modele.notifyObservers();
    }

    /**
     * Méthode qui sert de switch, utilise la méthode ordonnerUtilisationX avec X l'équipement
     * correspondant au ModeSelection actuel.
     *
     * @param cible La case qui à été cliqué par le joueur.
     */
    public void traiterClicCase(Case cible) {
        if (this.partieTerminee) return;

        switch (this.modeSelection) {
            case BLASTER:
                ordonnerUtilisationBlaster(this.indiceEnAttente, cible);
                resetMode();
                break;
            case JETPACK:
                ordonnerUtilisationJetpack(this.indiceEnAttente, cible);
                resetMode();
                break;
            case VISION:
                ordonnerUtilisationVision(this.indiceEnAttente, cible);
                resetMode();
                break;
            case NORMAL:
                break;
        }
    }

    /**
     * Méthode qui permet de réinitialiser le mode de séléction à celui d'origine.
     */
    private void resetMode() {
        this.modeSelection = ModeSelection.NORMAL;
        this.indiceEnAttente = -1;
        modele.notifyObservers();
    }

    /**
     * Méthode qui permet d'ordonner au joueur courant de donner un équipement à un autre joueur présent sur la même case.
     * @param indiceEquipement l'indice de l'équipement à donner
     * @param idJoueurReceveur l'id du joueur qui reçoit l'équipement
     */
    public void ordonnerDonEquipement(int indiceEquipement, int idJoueurReceveur) {
        Joueur j = this.modele.getJoueurs().get(this.idJoueur - 1);
        Equipement e = j.getEquipements().get(indiceEquipement);

        Joueur receveur = this.modele.getJoueurs().get(idJoueurReceveur - 1);

        // Vérification des ID
        if (indiceEquipement < 0 || indiceEquipement >= j.getEquipements().size()) {
            JOptionPane.showMessageDialog(null, "Équipement invalide !");
            return;
        }

        if (!receveur.getPosition().equals(receveur.getPosition())) {
            JOptionPane.showMessageDialog(null, "Le joueur n'est pas sur la même case !");
            return;
        }

        j.retirerEquipement(e);
        receveur.ajouterEquipement(e);
        this.modele.notifyObservers();
    }

    public void ordonnerDonEau(int idDonneur, int idReceveur, int quantite) {
        Joueur j = this.modele.getJoueurs().get(idDonneur - 1);
        Joueur receveur = this.modele.getJoueurs().get(idReceveur - 1);

        if (j.getEau() <= quantite) {
            JOptionPane.showMessageDialog(null, "Pas assez d'eau à donner !");
            return;
        }

        for(int i = 0; i < quantite; i++) {
            j.perdEau();
        }
        receveur.boire(quantite);
        this.modele.notifyObservers();
    }
}