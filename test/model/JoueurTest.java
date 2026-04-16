package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

public class JoueurTest {
    private Desert d;

    @BeforeEach
    public void setup() {
        d = new Desert();
        d.addJoueur(new Archeologue("Sofiane", d.getCase(0, 0), 1, Color.RED));
    }

    @Test
    public void joueurInitialisationTest() {
        Joueur j = d.getJoueurs().get(0);

        assertNotNull(j);
        assertEquals("Sofiane", j.getNom());
        assertNotNull(j.getPosition());
        assertSame(d.getCase(0, 0), j.getPosition());
    }

    @Test
    public void deplacementValideTest() {
        Joueur j = d.getJoueurs().get(0);

        assertSame(d.getCase(0, 0), j.getPosition());

        boolean res = d.deplacerJoueur(1, Direction.DROITE);

        assertTrue(res);
        assertSame(d.getCase(1, 0), j.getPosition());
    }

    @Test
    public void deplacementHorsPlateauTest() {
        Joueur j = d.getJoueurs().get(0);

        assertSame(d.getCase(0, 0), j.getPosition());

        boolean resHaut = d.deplacerJoueur(1, Direction.HAUT);
        boolean resGauche = d.deplacerJoueur(1, Direction.GAUCHE);

        assertFalse(resHaut);
        assertFalse(resGauche);
        assertSame(d.getCase(0, 0), j.getPosition());
    }

    @Test
    public void deplacementCaseBloqueeTest() {
        Joueur j = d.getJoueurs().get(0);
        Case cible = d.getCase(1, 0);

        cible.enSable();
        cible.enSable();

        assertTrue(cible.estBloquee());

        boolean res = d.deplacerJoueur(1, Direction.DROITE);

        assertFalse(res);
        assertSame(d.getCase(0, 0), j.getPosition());
    }

    @Test
    public void testBoireDepasseMax() {
        Joueur j = d.getJoueurs().get(0);
        j.boire(10);
        assertEquals(Joueur.EAU_MAX, j.getEau());
    }

    @Test
    public void testEstMort() {
        Joueur j = d.getJoueurs().get(0);
        assertFalse(j.estMort());

        for (int i = 0; i < Joueur.EAU_MAX; i++) j.perdEau();

        assertTrue(j.estMort());
        assertEquals(0, j.getEau());
    }

    @Test
    public void testPerdEauPasNegatif() {
        Joueur j = d.getJoueurs().get(0);
        for (int i = 0; i < Joueur.EAU_MAX + 5; i++) j.perdEau();

        assertEquals(0, j.getEau());
        assertFalse(j.getEau() < 0);
    }

    @Test
    public void testArcheologueProprietes() {
        Joueur arch = new Archeologue("Indy", d.getCase(0, 0), 1, Color.ORANGE);
        assertEquals(2, arch.getSableAEnlever());
    }

    @Test
    public void testExplorateurProprietes() {
        Joueur explo = new Explorateur("Dora", d.getCase(0, 0), 1, Color.GREEN);
        assertTrue(explo.peutActionDiag());
    }

    @Test
    public void testPorteuseDEauProprietes() {
        Joueur porteuse = new PorteuseDEau("Ariel", d.getCase(0, 0), 1, Color.CYAN);
        assertEquals(5, porteuse.getEau());
    }
}