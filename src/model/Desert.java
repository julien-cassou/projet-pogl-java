package model;

import java.util.ArrayList;
import java.util.Collections;

public class Desert extends Observable {
    public static final int TAILLE = 5;
    private Case[][] desert;
    private Case oeilCase;
    private Case zoneCrash;
    private Case zoneDecollage;
    private int indiceTempete = 1; // va au maximum à 14
    public static final int TEMPETE_MAX = 14;
    private ArrayList<Joueur> joueurs;
    private ArrayList<CaseIndice> indices;
    private ArrayList<Piece> inventairePiece;
    private Deck deckAction;
    private Deck deckEquipement;

    public Desert() {
        this.desert = new Case[TAILLE][TAILLE];
        this.indices = new ArrayList<>();
        initialiserDesertRandom();
        this.joueurs = new ArrayList<>();
        this.inventairePiece = new ArrayList<>();
        this.deckAction = new Deck(Deck.DeckType.ACTION);
        this.deckEquipement = new Deck(Deck.DeckType.EQUIPEMENT);
    }

    /**
     * Méthode auxilliaire qui permet de gérer la randomisation du placement des différentes Cases
     * du jeu.
     */
    private void initialiserDesertRandom() {
        ArrayList<int[]> positionPossible = new ArrayList<>();
        for (int i = 0; i < TAILLE; i++) {
            for (int j = 0; j < TAILLE; j++) {
                if (!(i == 2 && j == 2)) {
                    positionPossible.add(new int[]{i, j});
                }
            }
        }
        // Mélange la liste
        Collections.shuffle(positionPossible);

        // Ajout des Cases spéciales
        this.oeilCase = new Case(2, 2, true);
        this.desert[2][2] = this.oeilCase;

        int p[] = positionPossible.removeFirst();
        this.zoneCrash = new CaseCrash(p[0], p[1]);
        this.desert[p[0]][p[1]] = this.zoneCrash;

        int[] p2 = positionPossible.removeFirst();
        this.zoneDecollage = new CasePiste(p2[0], p2[1]);
        this.desert[p2[0]][p2[1]] = this.zoneDecollage;

        initOasis(positionPossible);
        initTunnels(positionPossible);
        initPieces(positionPossible);

        // Vide les positions dispos pour des Cases normales.
        while (!positionPossible.isEmpty()) {
            int[] temp = positionPossible.removeFirst();
            this.desert[temp[0]][temp[1]] = new Case(temp[0], temp[1], false);
        }
        initSable();
    }

    /**
     * Méthode qui intialise de manière aléatoire trois cases Oasis, dont une qui
     * est un mirage.
     *
     * @param pos notre Liste de coordonée disponible.
     */
    private void initOasis(ArrayList<int[]> pos) {
        int x1 = pos.getFirst()[0];
        int y1 = pos.getFirst()[1];
        CaseOasis c1 = new CaseOasis(x1, y1);
        this.desert[x1][y1] = c1;
        pos.removeFirst();

        int x2 = pos.getFirst()[0];
        int y2 = pos.getFirst()[1];
        CaseOasis c2 = new CaseOasis(x2, y2);
        this.desert[x2][y2] = c2;
        pos.removeFirst();

        int x3 = pos.getFirst()[0];
        int y3 = pos.getFirst()[1];
        CaseMirage c3 = new CaseMirage(x3, y3);
        this.desert[x3][y3] = c3;
        pos.removeFirst();
    }

    /**
     * Initialise les deux tunnels du plateau.
     * On prend deux tunnels fixes pour simplifier l'implémentation
     * comme suggéré dans le sujet.
     *
     * @param pos Liste de coordonnée disponible
     */
    private void initTunnels(ArrayList<int[]> pos) {
        int x1 = pos.getFirst()[0];
        int y1 = pos.getFirst()[1];
        pos.removeFirst();
        int x2 = pos.getFirst()[0];
        int y2 = pos.getFirst()[1];
        pos.removeFirst();

        CaseTunnel t1 = new CaseTunnel(x1, y1);
        this.desert[x1][y1] = t1;
        CaseTunnel t2 = new CaseTunnel(x2, y2);
        this.desert[x2][y2] = t2;
        t1.setTP(t2);
        t2.setTP(t1);
    }

    /**
     * Méthode qui permet d'introduire dans le desert les différentes CaseIndice
     * de manière complétement aléatoire.
     *
     * @param pos la Liste de position disponible.
     */
    private void initPieces(ArrayList<int[]> pos) {
        CaseIndice temp = null;
        for (int i = 1; i <= 8; i++) {
            int[] p = pos.removeFirst();
            Piece piece;
            if (i <= 2) piece = Piece.GYROSCOPE;
            else if (i <= 4) piece = Piece.BOUSSOLE;
            else if (i <= 6) piece = Piece.PROPULSEUR;
            else piece = Piece.CRISTAL;

            CaseIndice c = new CaseIndice(p[0], p[1], piece, (i % 2) == 0);
            this.desert[p[0]][p[1]] = c;
            this.indices.add(c);

            if (i % 2 != 0) {
                temp = c;
            } else {
                c.setPair(temp);
                temp.setPair(c);
            }
        }
    }

    /**
     * Méthode utilisée par le constructeur permettant l'initialisation du niveau
     * de sable de début de partie.
     */
    private void initSable() {
        int[][] posSable = {{0, 2}, {1, 1}, {1, 3}, {2, 0}, {2, 4}, {3, 1}, {3, 3}, {4, 2}};
        for (int[] pos : posSable) {
            this.desert[pos[0]][pos[1]].enSable();
        }
    }

    public void addJoueur(Joueur j) {
        this.joueurs.add(j);
    }

    /**
     * Méthode comptant le nombre de tuile Sable répartie sur l'ensemble
     * du plateau de Jeu.
     *
     * @return res, le nombre de Tuile sable actuellement utilisée.
     */
    public int sableTot() {
        int res = 0;
        for (int i = 0; i < TAILLE; i++) {
            for (int j = 0; j < TAILLE; j++) {
                res += this.desert[i][j].getNiveauSable();
            }
        }
        return res;
    }

    /**
     * Méthode qui donne la case voisine d'une case donnée dans une direction précise.
     *
     * @param c   La case de référence.
     * @param dir La direction du voisin.
     * @return La Case voisine ou null si on sort des limites du plateau.
     */
    public Case getVoisin(Case c, Direction dir) {
        int x = c.getX();
        int y = c.getY();

        switch (dir) {
            case HAUT:
                y--;
                break;
            case BAS:
                y++;
                break;
            case GAUCHE:
                x--;
                break;
            case DROITE:
                x++;
                break;
            case HAUT_GAUCHE:
                x--; y--;
                break;
            case HAUT_DROIT:
                x++; y--;
                break;
            case BAS_DROIT:
                x++; y++;
                break;
            case BAS_GAUCHE:
                x--; y++;
                break;
            default:
                return null;
        }

        // Vérification des bornes
        if (x >= 0 && x < TAILLE && y >= 0 && y < TAILLE) {
            return this.desert[x][y];
        }
        return null;
    }


    /**
     * Méthode qui fait monter d'un cran le niveau de la tempête, et test si elle atteint le seuil maximum.
     */
    public void monterTempete() {
        this.indiceTempete++;
        if (indiceTempete > TEMPETE_MAX) {
            System.out.println("> DEFAITE - La tempête vous a ensevelis ! ");
        }
        notifyObservers();
    }

    /**
     * Méthode qui indique si une des conditions de défaite est rempli.
     * C'est à dire, plus assez de tuile sable disponible ou indicateur de tempête
     * trop fort.
     *
     * @return true si une des conditions est rempli, false sinon.
     */
    public int estPerdu() {
        if (this.indiceTempete > TEMPETE_MAX) return 1;
        else if (this.sableTot() >= 43) return 2;
        for (Joueur j : this.joueurs) {
            if (j.estMort()) return 3;
        }
        return -1;
    }

    /**
     * Méthode qui test si la partie à été gagné par les joueurs.
     * Ils sont tous sur la case de décollage, et toutes les pièces ont été récolté.
     *
     * @return true si les conditions sont remplis, false sinon.
     */
    public boolean estGagne() {
        for (Joueur j : this.joueurs) {
            if (!j.getPosition().equals(this.zoneDecollage)) return false;
        }
        return this.inventairePiece.size() == 4;
    }

    /**
     * Méthode utilisé par le souffle de la Tempête.
     * Elle déplace les cases voisines de "L'oeil de la Tempête" selon le facteur force passé en paramètre.*
     * @param d     La direction dans laquelle la Tempête se produit
     * @param force Le "degré" de dommage de la Tempête.
     */
    public void souffler(Direction d, int force) {
        Direction op = d.dirOpposee();
        if (op == null) return;

        for (int i = 0; i < force; i++) {
            Case v = getVoisin(oeilCase, op);
            if (v != null) {
                int ox = oeilCase.getX(), oy = oeilCase.getY();
                int vx = v.getX(), vy = v.getY();

                // Échanger dans le tableau
                desert[ox][oy] = v;
                desert[vx][vy] = oeilCase;

                // Mettre à jour les coordonnées
                oeilCase.setX(vx);
                oeilCase.setY(vy);
                v.setX(ox);
                v.setY(oy);

                v.enSable();
            }
        }
        notifyObservers();
    }

    /**
     * Méthode qui donne le nombres de carte à tirer à la fin du tour.
     *
     * @return un entier indiquant le nombre de case à tirer.
     */
    public int getForceTempete() {
        if (indiceTempete <= 2) return 2;
        if (indiceTempete <= 5) return 3;
        if (indiceTempete <= 9) return 4;
        if (indiceTempete <= 12) return 5;
        if (indiceTempete <= TEMPETE_MAX) return 6;
        return 7;
    }

    /**
     * Méthode implémentant le tirage de carte dans le deck.
     * Utilise la carte piocher.
     */
    public void declencherTempete() {
        Card c = this.deckAction.piocher();
        Card.TypeCarte type = c.getType();

        switch (type) {
            case SOUFFLE -> {
                int force = c.getForce();
                Direction d = c.getDirection();
                this.souffler(d, force);
            }
            case VAGUE_CHALEUR -> this.vagueDeChaleur();
            case TEMPETE -> this.monterTempete();
        }
    }


    /**
     * Méthode auxiliaire à déclencherTempête, si on tire la carte vague de chaleur.
     * Les joueurs situés sur un tunnel révélé sont protégés et ne perdent pas d'eau.
     */
    public void vagueDeChaleur() {
        for (Joueur j : this.joueurs) {
            Case position = j.getPosition();

            boolean protegeParTunnel =
                    position instanceof CaseTunnel && position.estExploree();

            boolean protegeParBouclier = j.aBouclierSolaireActif();

            if (protegeParBouclier) {
                j.consommerBouclierSolaire();
                continue;
            }
            if (!protegeParTunnel) {
                j.perdEau();
            }
        }
    }


    /**
     * Déplace le joueur dans la direction indiquée si le déplacement est possible.
     * Un déplacement est possible seulement si la case voisine existe
     * et qu'elle n'est pas bloquée et que la case actuelle aussi.
     *
     * @param dir la direction dans laquelle on veut déplacer le joueur
     * @return true si le joueur a été déplacé, false sinon
     */
    public boolean deplacerJoueur(int id, Direction dir) {
        Joueur j = this.joueurs.get(id - 1);
        Case actuelle = j.getPosition();
        if (actuelle.estBloquee()) return false;
        Case cible = getVoisin(actuelle, dir);

        if (cible == null) return false;
        if (cible.estBloquee()) return false;

        j.setPosition(cible);
        return true;
    }

    /**
     * Retire une tonne de sable de la case cible si le creusage est possible.
     * Le creusage échoue si la case est nulle, si c'est l'oeil de la tempête
     * ou si elle ne contient déjà plus de sable.
     *
     * @param cible la case sur laquelle on veut creuser
     * @return true si une tonne de sable a bien été retirée, false sinon
     */
    private boolean creuserCase(Case cible, Joueur joueur) {
        if (cible == null || cible.estOeil() || cible.getNiveauSable() == 0) {
            return false;
        }
        int sableAEnlever = joueur.getSableAEnlever();
        for (int i = 0; i < sableAEnlever && cible.getNiveauSable() > 0; i++) {
            cible.deSable();
        }
        return true;
    }


    /**
     * Permet au joueur d'identifiant id de creuser sur la case où il se trouve.
     *
     * @param id l'identifiant du joueur
     * @return true si le creusage a réussi, false sinon
     */
    public boolean creuserIci(int id) {
        Joueur j = this.joueurs.get(id - 1);
        Case actuelle = j.getPosition();
        return creuserCase(actuelle, j);
    }


    /**
     * Permet au joueur d'identifiant id de creuser sur une case adjacente
     * dans la direction indiquée.
     * Le creusage échoue si la case voisine n'existe pas, si c'est l'oeil
     * de la tempête, ou si elle ne contient pas de sable.
     *
     * @param id  l'identifiant du joueur
     * @param dir la direction de la case voisine à creuser
     * @return true si le creusage a réussi, false sinon
     */
    public boolean creuserVoisin(int id, Direction dir) {
        Joueur j = this.joueurs.get(id - 1);
        Case actuelle = j.getPosition();
        Case cible = getVoisin(actuelle, dir);
        return creuserCase(cible, j);
    }

    /**
     * Permet au joueur d'explorer la case sur laquelle il se trouve.
     * Il gagne une carte à l'exploration !
     * Une case ne peut être explorée qu'une seule fois.
     * Une case ensablée ne peut pas être explorée.
     * Si la case est une oasis, tous les joueurs présents dessus gagnent 2 d'eau.
     *
     * @param id l'identifiant du joueur qui explore
     * @return true si l'exploration a réussi, false sinon
     */
    public boolean explorerCase(int id) {
        Joueur j = this.joueurs.get(id - 1);
        Case actuelle = j.getPosition();

        if (actuelle == null) {
            return false;
        }
        if (actuelle.estOeil()) {
            return false;
        }
        if (actuelle.estExploree()) {
            if (j instanceof PorteuseDEau && actuelle instanceof CaseOasis) {
                ArrayList<Joueur> jArray = new ArrayList<>();
                jArray.add(j);
                actuelle.effetExploration(jArray);
                return true;
            }
            return false;
        }
        if (actuelle.getNiveauSable() > 0) {
            return false;
        }

        actuelle.explorer();
        actuelle.effetExploration(this.joueurs);
        Card carte = this.deckEquipement.piocher();
        if( carte != null) {
            switch (carte.getType()) {
                case EQUIPEMENT_VISION -> {
                    Equipement v = new EquipementVision();
                    j.ajouterEquipement(v);
                }
                case EQUIPEMENT_JETPACK -> {
                    Equipement v = new EquipementJetpack();
                    j.ajouterEquipement(v);
                }
                case EQUIPEMENT_BOUCLIER -> {
                    Equipement v = new EquipementBouclierSolaire();
                    j.ajouterEquipement(v);
                }
                case EQUIPEMENT_BLASTER -> {
                    Equipement v = new EquipementBlaster();
                    j.ajouterEquipement(v);
                }
            }
        }
        return true;
    }


    /**
     * Déplace le joueur d'un tunnel révélé à l'autre pour 1 action.
     * Le déplacement échoue si :
     * - le joueur n'est pas sur un tunnel,
     * - le tunnel de départ n'est pas révélé,
     * - le tunnel de départ est bloqué,
     * - le tunnel d'arrivée n'est pas révélé,
     * - le tunnel d'arrivée est bloqué.
     *
     * @param id l'identifiant du joueur
     * @return true si le déplacement a réussi, false sinon
     */
    public boolean deplacerParTunnel(int id) {
        Joueur j = this.joueurs.get(id - 1);
        Case actuelle = j.getPosition();

        if (actuelle == null) {
            return false;
        }
        if (!(actuelle instanceof CaseTunnel)) {
            return false;
        }
        if (!actuelle.estExploree()) {
            return false;
        }
        if (actuelle.estBloquee()) {
            return false;
        }

        CaseTunnel actu = (CaseTunnel) actuelle;
        CaseTunnel autreTunnel = actu.getTP();

        if (autreTunnel == null) {
            return false;
        }
        if (!autreTunnel.estExploree()) {
            return false;
        }
        if (autreTunnel.estBloquee()) {
            return false;
        }

        j.setPosition(autreTunnel);
        return true;
    }


    /**
     * Méthode utilisé par le contrôleur, elle test si le ramassage effectué au coordonnée
     * passé en paramètre donne quelque chose.
     *
     * @param pos Coordonnée du joueur qui effectue l'action.
     * @return une Piece si le ramassage réussi, null sinon.
     */
    public Piece rammassageAux(int[] pos) {
        int x = pos[0];
        int y = pos[1];

        for (int i = 0; i < this.indices.size(); i += 2) {
            CaseIndice actu = this.indices.get(i);
            CaseIndice pair = actu.getPair();

            if (actu.estExploree() && pair.estExploree()) {
                int[] coordPiece = actu.calculCoordPiece();
                if (coordPiece[0] == x && coordPiece[1] == y) {
                    Piece p = actu.getPiece();
                    if (!this.inventairePiece.contains(p)) {
                        this.inventairePiece.add(p);
                        return p;
                    }
                }
            }
        }

        return null;
    }

    public void addPieceTest(Piece p) {
        this.inventairePiece.add(p);
    }

    /**
     * Enlève tout le sable d'une case.
     *
     * @param cible la case ciblée
     * @return true si l'action a réussi, false sinon
     */
    public boolean blasterCase(Case cible) {
        if (cible == null) return false;
        if (cible.estOeil()) return false;
        if (cible.getNiveauSable() == 0) return false;

        while (cible.getNiveauSable() > 0) {
            cible.deSable();
        }
        return true;
    }


    /**
     * Déplace un joueur vers n'importe quelle case valide.
     * Peut aussi déplacer un autre joueur s'il se trouvait sur la même case de départ.
     *
     * @param porteur le joueur qui utilise le jetpack
     * @param destination la case d'arrivée
     * @param autreJoueur le joueur transporté en plus (peut être null)
     * @return true si le déplacement a réussi, false sinon
     */
    public boolean deplacerJetpack(Joueur porteur, Case destination, Joueur autreJoueur) {
        if (porteur == null || destination == null) return false;
        if (destination.estOeil()) return false;

        Case depart = porteur.getPosition();
        porteur.setPosition(destination);

        if (autreJoueur != null && autreJoueur.getPosition().equals(depart)) {
            autreJoueur.setPosition(destination);
        }

        notifyObservers();
        return true;
    }

    /**
     * Donne une description de la case sans l'explorer.
     *
     * @param cible la case observée
     * @return une description textuelle de la case
     */
    public String voirCase(Case cible) {
        if (cible == null || cible.estExploree()) return null;
        if (cible.estOeil()) return "OEIL";

        if (cible instanceof CaseOasis) return "OASIS";
        if (cible instanceof CaseMirage) return "MIRAGE";
        if (cible instanceof CaseTunnel) return "TUNNEL";
        if (cible instanceof CaseCrash) return "CRASH";
        if (cible instanceof CasePiste) return "PISTE";

        if (cible instanceof CaseIndice indice) {
            if (indice.estLigne()) {
                return "INDICE LIGNE " + indice.getPiece();
            } else {
                return "INDICE COLONNE " + indice.getPiece();
            }
        }

        return "NORMALE";
    }


    // Getters
    public Case getCase(int x, int y) {return this.desert[x][y];}
    public Case getOeil() {return this.oeilCase;}
    public int getIndiceTempete() {return this.indiceTempete;}
    public ArrayList<Joueur> getJoueurs() {return this.joueurs;}
    public Case getZoneCrash() {return this.zoneCrash;}
    public ArrayList<Piece> getInventairePiece() {return this.inventairePiece;}
    public Case getZoneDecollage() {return this.zoneDecollage;}
    public Deck getDeckAction() { return this.deckAction; }
    public Deck getDeckEquipement() { return this.deckEquipement; }

    @Override
    public String toString() {
        StringBuilder res = new StringBuilder();
        for (int i = 0; i < TAILLE; i++) {
            for (int j = 0; j < TAILLE; j++) {
                res.append(this.desert[i][j]);
            }
            res.append("\n");
        }
        return res.toString();
    }

    // ============================ Fonctions utilisés par les TESTS ====================================

    public Desert(int Test) {
        this.desert = new Case[TAILLE][TAILLE];
        for (int i = 0; i < TAILLE; i++) {
            for (int j = 0; j < TAILLE; j++) {
                boolean isOeil = (i == 2 && j == 2);
                if (isOeil) {
                    this.oeilCase = new Case(i, j, isOeil);
                    this.desert[i][j] = this.oeilCase;
                } else this.desert[i][j] = new Case(i, j, isOeil);
            }
        }
        initOasis();
        initTunnels();
        this.joueurs = new ArrayList<>();
        this.indices = new ArrayList<>();
        this.inventairePiece = new ArrayList<>();
        this.deckAction = new Deck(Deck.DeckType.ACTION);
        this.deckEquipement = new Deck(Deck.DeckType.EQUIPEMENT);

        this.zoneCrash = new CaseCrash(0, 0);
        this.desert[0][0] = this.zoneCrash;

        // GYROSCOPE — intersection (3,3)
        CaseIndice gi1 = new CaseIndice(0, 3, Piece.GYROSCOPE, true);
        CaseIndice gi2 = new CaseIndice(3, 0, Piece.GYROSCOPE, false);
        gi1.setPair(gi2);
        gi2.setPair(gi1);
        this.desert[0][3] = gi1;
        this.desert[3][0] = gi2;
        this.indices.add(gi1);
        this.indices.add(gi2);

        // BOUSSOLE — intersection (4,1)
        CaseIndice bi1 = new CaseIndice(0, 1, Piece.BOUSSOLE, true);
        CaseIndice bi2 = new CaseIndice(4, 0, Piece.BOUSSOLE, false);
        bi1.setPair(bi2);
        bi2.setPair(bi1);
        this.desert[0][1] = bi1;
        this.desert[4][0] = bi2;
        this.indices.add(bi1);
        this.indices.add(bi2);

        // PROPULSEUR — intersection (3,4)
        CaseIndice pi1 = new CaseIndice(2, 4, Piece.PROPULSEUR, true);
        CaseIndice pi2 = new CaseIndice(3, 2, Piece.PROPULSEUR, false);
        pi1.setPair(pi2);
        pi2.setPair(pi1);
        this.desert[2][4] = pi1;
        this.desert[3][2] = pi2;
        this.indices.add(pi1);
        this.indices.add(pi2);

        // CRISTAL — intersection (3,3)
        CaseIndice ci1 = new CaseIndice(4, 3, Piece.CRISTAL, true);
        CaseIndice ci2 = new CaseIndice(3, 4, Piece.CRISTAL, false);
        ci1.setPair(ci2);
        ci2.setPair(ci1);
        this.desert[4][3] = ci1;
        this.desert[3][4] = ci2;
        this.indices.add(ci1);
        this.indices.add(ci2);

        // Zone de décollage pour tester estGagne()
        this.zoneDecollage = new CasePiste(4, 4);
        this.desert[4][4] = this.zoneDecollage;
        initSable();
    }


    /**
     * Méthode de Test
     * Initialise les trois oasis du plateau avec l'un d'entre eux qui est un mirage.
     */
    private void initOasis() {
        this.desert[0][4] = new CaseOasis(0, 4);
        this.desert[4][0] = new CaseOasis(4, 0);
        this.desert[4][4] = new CaseMirage(4, 4);
    }

    /**
     * Méthode de Test
     * Initialise les deux tunnels du plateau.
     * On prend deux tunnels fixes pour simplifier l'implémentation
     * comme suggéré dans le sujet.
     */
    private void initTunnels() {
        CaseTunnel t1 = new CaseTunnel(1, 1);
        CaseTunnel t2 = new CaseTunnel(4, 2);
        t1.setTP(t2);
        t2.setTP(t1);
        this.desert[1][1] = t1;
        this.desert[4][2] = t2;
    }
}