package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.awt.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class DesertTest {
    private Desert d;

    @BeforeEach
    public void setup() {
        d = new Desert(0);
        d.addJoueur(new Archeologue("Sofiane", d.getZoneCrash(), 1, Color.RED));
        d.addJoueur(new Archeologue("Julien", d.getZoneCrash(), 2, Color.BLUE));
    }

    @Test
    public void oeilPlacement() {
        Case c = d.getCase(2,2);
        assertTrue(c.estOeil());
    }

    @Test
    public void sableTest() {
        assertEquals(8, d.sableTot());
        Case c = d.getCase(1,1);
        c.enSable();
        assertEquals(9, d.sableTot());
        c.deSable();
        assertEquals(8, d.sableTot());
    }

    @Test
    public void seuilBloquage() {
        Case c = d.getCase(1,1);
        assertFalse(c.estBloquee());
        c.enSable();
        c.enSable();
        assertTrue(c.estBloquee());
    }

    @Test
    public void progressionTempeteTest() {
        int indice = d.getIndiceTempete();
        int force = d.getForceTempete();

        d.monterTempete();
        assertTrue(indice < d.getIndiceTempete());

        for(int i = 0; i < 5; i++) {
            d.monterTempete();
        }

        assertTrue(force < d.getForceTempete());
    }

    @Test
    public void testSoufflerLogique() {
        d.souffler(Direction.HAUT, 1);
        assertFalse(d.getCase(2, 2).estOeil());
        assertTrue(d.getCase(2, 3).estOeil());
    }

    @Test
    public void testBordsPlateau() {
        d.souffler(Direction.HAUT, 2);
        assertTrue(d.getCase(2, 4).estOeil());

        assertDoesNotThrow(() -> {
            d.souffler(Direction.HAUT, 1);
        });
        assertTrue(d.getCase(2, 4).estOeil());
    }

    @Test
    public void testTempeteDirection() {
        d.souffler(Direction.GAUCHE, 2);
        assertTrue(d.getCase(4, 2).estOeil());
        assertFalse(d.getCase(2, 2).estOeil());

        d.souffler(Direction.BAS, 2);
        assertTrue(d.getCase(4, 0).estOeil());
        assertFalse(d.getCase(4, 2).estOeil());

        d.souffler(Direction.DROITE, 3);
        assertTrue(d.getCase(1, 0).estOeil());
        assertFalse(d.getCase(4, 0).estOeil());

        d.souffler(Direction.HAUT, 2);
        assertTrue(d.getCase(1, 2).estOeil());
        assertFalse(d.getCase(1, 0).estOeil());
    }

    @Test
    public void testCreuserIciSucces() {
        d.getJoueurs().get(0).setPosition(d.getCase(1, 1));

        assertEquals(1, d.getCase(1, 1).getNiveauSable());
        assertTrue(d.creuserIci(1));
        assertEquals(0, d.getCase(1, 1).getNiveauSable());
    }

    @Test
    public void testCreuserIciEchecCaseVide() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 0));

        assertEquals(0, d.getCase(0, 0).getNiveauSable());
        assertFalse(d.creuserIci(1));
        assertEquals(0, d.getCase(0, 0).getNiveauSable());
    }

    @Test
    public void testCreuserIciEchecSurOeil() {
        d.getJoueurs().get(0).setPosition(d.getCase(2, 2));

        assertTrue(d.getCase(2, 2).estOeil());
        assertFalse(d.creuserIci(1));
        assertTrue(d.getCase(2, 2).estOeil());
        assertEquals(0, d.getCase(2, 2).getNiveauSable());
    }

    @Test
    public void testCreuserVoisinSucces() {
        d.getJoueurs().get(0).setPosition(d.getCase(1, 0));

        assertEquals(1, d.getCase(1, 1).getNiveauSable());
        assertTrue(d.creuserVoisin(1, Direction.BAS));
        assertEquals(0, d.getCase(1, 1).getNiveauSable());
    }

    @Test
    public void testCreuserVoisinEchecHorsPlateau() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 0));

        assertFalse(d.creuserVoisin(1, Direction.HAUT));
        assertFalse(d.creuserVoisin(1, Direction.GAUCHE));
    }

    @Test
    public void testCreuserVoisinEchecCaseVide() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 0));

        assertEquals(0, d.getCase(1, 0).getNiveauSable());
        assertFalse(d.creuserVoisin(1, Direction.DROITE));
        assertEquals(0, d.getCase(1, 0).getNiveauSable());
    }

    @Test
    public void testCreuserVoisinEchecSurOeil() {
        d.getJoueurs().get(0).setPosition(d.getCase(2, 1));

        assertTrue(d.getCase(2, 2).estOeil());
        assertFalse(d.creuserVoisin(1, Direction.BAS));
        assertTrue(d.getCase(2, 2).estOeil());
        assertEquals(0, d.getCase(2, 2).getNiveauSable());
    }

    @Test
    public void testExplorerOasisSucces() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 4));

        assertFalse(d.getCase(0, 4).estExploree());
        assertTrue(d.explorerCase(1));
        assertTrue(d.getCase(0, 4).estExploree());
    }

    @Test
    public void testExplorerOasisDonneDeuxEauxAuJoueurPresent() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(0, 4));
        j1.perdEau();
        j1.perdEau(); // eau = 2

        assertEquals(2, j1.getEau());

        assertTrue(d.explorerCase(1));

        assertEquals(4, j1.getEau());
    }

    @Test
    public void testExplorerOasisDonneDeuxEauxATousLesJoueursSurLaCase() {
        Joueur j1 = d.getJoueurs().get(0);
        Joueur j2 = d.getJoueurs().get(1);

        j1.setPosition(d.getCase(0, 4));
        j2.setPosition(d.getCase(0, 4));

        j1.perdEau();
        j1.perdEau(); // eau = 2
        j2.perdEau(); // eau = 3

        assertEquals(2, j1.getEau());
        assertEquals(3, j2.getEau());

        assertTrue(d.explorerCase(1));

        assertEquals(4, j1.getEau());
        assertEquals(5, j2.getEau());
    }

    @Test
    public void testExplorerEchecCaseDejaExploree() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 4));

        assertTrue(d.explorerCase(1));
        assertTrue(d.getCase(0, 4).estExploree());

        assertFalse(d.explorerCase(1));
    }

    @Test
    public void testExplorerEchecCaseEnsablee() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 4));
        d.getCase(0, 4).enSable();

        assertEquals(1, d.getCase(0, 4).getNiveauSable());
        assertFalse(d.explorerCase(1));
        assertFalse(d.getCase(0, 4).estExploree());
    }

    @Test
    public void testVagueDeChaleurTunnelExploreProtege() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(1, 1));

        d.getCase(1,1).deSable();
        assertTrue(d.explorerCase(1)); // on révèle le tunnel
        assertEquals(4, j1.getEau());

        d.vagueDeChaleur();

        assertEquals(4, j1.getEau());
    }

    @Test
    public void testVagueDeChaleurTunnelNonExploreNeProtegePas() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(0, 1));

        assertEquals(4, j1.getEau());

        d.vagueDeChaleur();

        assertEquals(3, j1.getEau());
    }

    @Test
    public void testVagueDeChaleurCaseNormaleFaitPerdreEau() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(0, 0));

        assertEquals(4, j1.getEau());

        d.vagueDeChaleur();

        assertEquals(3, j1.getEau());
    }

    @Test
    public void testExplorerOeil() {
        d.getJoueurs().get(0).setPosition(d.getCase(2, 2));
        assertFalse(d.explorerCase(1));
    }

    @Test
    public void testExplorerMirageNeDoннePasEau() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(4, 4));
        int eauAvant = j1.getEau();

        assertTrue(d.explorerCase(1));
        assertTrue(d.getCase(4, 4).estExploree());
        assertEquals(eauAvant, j1.getEau()); // pas d'eau gagnée
    }

    @Test
    public void testDeplacerParTunnelSucces() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(1, 1));

        d.getCase(1,1).deSable();
        d.explorerCase(1); // révèle t1
        d.getJoueurs().get(1).setPosition(d.getCase(4, 2));
        d.getCase(4,2).deSable();
        d.explorerCase(2); // révèle t2 avec joueur 2

        assertTrue(d.deplacerParTunnel(1));
        assertSame(d.getCase(4, 2), j1.getPosition());
    }

    @Test
    public void testDeplacerParTunnelEchecPasSurTunnel() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(0, 0));
        assertFalse(d.deplacerParTunnel(1));
    }

    @Test
    public void testDeplacerParTunnelEchecTunnelNonExplore() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(0, 1));
        assertFalse(d.deplacerParTunnel(1));
    }

    @Test
    public void testDeplacerParTunnelEchecDestinationNonExplorée() {
        Joueur j1 = d.getJoueurs().get(0);
        j1.setPosition(d.getCase(0, 1));
        d.explorerCase(1); // révèle t1 seulement

        assertFalse(d.deplacerParTunnel(1)); // t2 pas encore révélé
    }

    @Test
    public void testDeplacerParTunnelEchecDestinationBloquee() {
        Joueur j1 = d.getJoueurs().get(0);
        Joueur j2 = d.getJoueurs().get(1);

        j1.setPosition(d.getCase(0, 1));
        d.explorerCase(1);

        j2.setPosition(d.getCase(4, 3));
        d.explorerCase(2);

        d.getCase(4, 2).enSable();
        d.getCase(4, 2).enSable(); // bloque t2

        j1.setPosition(d.getCase(0, 1));
        assertFalse(d.deplacerParTunnel(1));
    }

    @Test
    public void testRamassageEchecIndicesNonExplores() {
        d.getJoueurs().get(0).setPosition(d.getCase(3, 3));
        // aucun indice exploré → null
        assertNull(d.rammassageAux(new int[]{3, 3}));
    }

    @Test
    public void testRamassageEchecMauvaiseCoordsIntersection() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 3));
        d.explorerCase(1); // explore i1
        d.getJoueurs().get(0).setPosition(d.getCase(3, 0));
        d.getJoueurs().get(1).setPosition(d.getCase(3, 0));
        d.explorerCase(2); // explore i2

        // les deux explorés mais joueur pas à l'intersection (3,3)
        assertNull(d.rammassageAux(new int[]{0, 0}));
    }

    @Test
    public void testRamassageSucces() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 3));
        d.explorerCase(1);
        d.getJoueurs().get(0).setPosition(d.getCase(3, 0));
        d.getJoueurs().get(1).setPosition(d.getCase(3, 0));
        d.explorerCase(2);

        // joueur à l'intersection → récupère la pièce
        Piece p = d.rammassageAux(new int[]{3, 3});
        assertEquals(Piece.GYROSCOPE, p);
    }

    @Test
    public void testRamassageEchecPieceDejaRamassee() {
        d.getJoueurs().get(0).setPosition(d.getCase(0, 3));
        d.explorerCase(1);
        d.getJoueurs().get(0).setPosition(d.getCase(3, 0));
        d.getJoueurs().get(1).setPosition(d.getCase(3, 0));
        d.explorerCase(2);

        d.rammassageAux(new int[]{3, 3}); // premier ramassage
        assertNull(d.rammassageAux(new int[]{3, 3})); // déjà dans l'inventaire
    }

    @Test
    public void TestPartieGagnante() {
        // Ramassage GYROSCOPE
        d.getJoueurs().get(0).setPosition(d.getCase(0, 3));
        d.explorerCase(1);
        d.getJoueurs().get(0).setPosition(d.getCase(3, 0));
        d.explorerCase(1);
        assertTrue(d.rammassageAux(new int[]{3, 3}).equals(Piece.GYROSCOPE));

        // Ramassage BOUSSOLE
        d.getJoueurs().get(1).setPosition(d.getCase(0, 1));
        d.explorerCase(2);
        d.getJoueurs().get(1).setPosition(d.getCase(4, 0));
        d.explorerCase(2);
        assertTrue(d.rammassageAux(new int[]{4, 1}).equals(Piece.BOUSSOLE));

        // Ramassage PROPULSEUR
        d.getJoueurs().get(1).setPosition(d.getCase(2, 4));
        d.getCase(2,4).deSable();
        d.explorerCase(2);
        d.getJoueurs().get(1).setPosition(d.getCase(3, 2));
        d.explorerCase(2);
        assertTrue(d.rammassageAux(new int[]{3, 4}).equals(Piece.PROPULSEUR));

        // Ramassage CRISTAL
        d.getJoueurs().get(0).setPosition(d.getCase(4, 3));
        d.explorerCase(1);
        d.getJoueurs().get(0).setPosition(d.getCase(3, 4));
        d.explorerCase(1);
        assertTrue(d.rammassageAux(new int[]{3, 3}).equals(Piece.CRISTAL));

        d.getJoueurs().get(0).setPosition(d.getZoneDecollage());
        assertFalse(d.estGagne());
        d.getJoueurs().get(1).setPosition(d.getZoneDecollage());
        assertTrue(d.estGagne());
    }

    @Test
    public void testDeclencherTempeteAjouteSable() {
        int avant = d.sableTot();
        d.declencherTempete();
        int apres = d.sableTot();

        assertTrue(apres >= avant);
        assertFalse(d.getOeil().getNiveauSable() > 0);
    }

    @Test
    public void testVoirCaseDescripstion() {
        Case oasis = d.getCase(0, 4);
        d.getJoueurs().get(0).setPosition(oasis);

        assertEquals("OASIS", d.voirCase(oasis));

        // Après exploration
        d.explorerCase(1);
        assertNull(d.voirCase(oasis));
    }

    @Test
    public void testBlasterVideUneCaseCompletement() {
        Case c = d.getCase(1, 1);
        c.enSable();
        c.enSable();
        c.enSable();

        assertTrue(d.blasterCase(c));
        assertEquals(0, c.getNiveauSable());
    }

    @Test
    public void testBlasterEchecOeil() {
        assertFalse(d.blasterCase(d.getOeil()));
    }

    @Test
    public void testJetpackDeplacementAvecPassager() {
        Joueur j1 = d.getJoueurs().get(0);
        Joueur j2 = d.getJoueurs().get(1);

        j1.setPosition(d.getCase(0, 0));
        j2.setPosition(d.getCase(0, 0));
        Case dest = d.getCase(3, 3);

        assertTrue(d.deplacerJetpack(j1, dest, j2));
        assertSame(dest, j1.getPosition());
        assertSame(dest, j2.getPosition());
    }

    @Test
    public void testArcheologueCreusePlusFort() {
        Case c = d.getCase(1, 1);
        d.getJoueurs().get(0).setPosition(c);
        c.enSable();
        c.enSable();
        c.enSable(); // Niveau de sable = 4

        assertTrue(d.creuserIci(1));

        assertEquals(2, c.getNiveauSable());
    }

    @Test
    public void testPorteuseDEauVoisinsAdjacents() {
        d.getJoueurs().clear();
        PorteuseDEau porteuse = new PorteuseDEau("Ariel", d.getCase(1, 1), 1, Color.CYAN);
        Joueur j2 = new Explorateur("Dora", d.getCase(1, 2), 2, Color.GREEN);
        Joueur j3 = new Archeologue("Indy", d.getCase(4, 4), 3, Color.ORANGE);

        d.addJoueur(porteuse);
        d.addJoueur(j2);
        d.addJoueur(j3);

        ArrayList<Joueur> voisins = porteuse.getVoisin(d);

        assertTrue(voisins.contains(j2));
        assertFalse(voisins.contains(j3));
    }
}