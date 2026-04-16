package model;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Collections;

public class Deck {
    public enum DeckType { ACTION, EQUIPEMENT }

    private DeckType type;
    private ArrayList<Card> deck;
    private ArrayList<Card> defausse;

    // Constructeur deckAction
    public Deck(DeckType type) {
        this.deck = new ArrayList<>();
        this.defausse = new ArrayList<>();
        this.type = type;
        if (type == DeckType.ACTION) initDeck();
        else initDeckEquipement();
        this.shuffleDeck();
    }

    /**
     * Méthode qui permet d'ajouter une carte dans le deck de carte.
     * @param c la Carte à ajouter.
     */
    public void addCard(Card c) { this.deck.add(c); }

    /**
     * Méthode qui permet de piocher une carte du deck.
     */
    public Card piocher() {
        if (this.deck.isEmpty()) {
            if(this.defausse.isEmpty()) {
                return null;
            }
            this.deck = this.defausse;
            this.defausse = new ArrayList<>();
        }
        Card c = this.deck.removeFirst();
        if(this.type == DeckType.ACTION) this.defausse.add(c);
        return c;
    }

    /**
     * Méthode qui permet de réinitialiser le deck si il est vide et de le mélanger.
     * Sinon le mélange simplement.
     */
    public void shuffleDeck() {
        Collections.shuffle(this.deck);
    }

    /**
     * Méthode auxiliaire qui initlialise un deck d'Action.
     */
    private void initDeck() {
        // Vague de Chaleur
        for (int i = 1; i <= 4; i++) {
            Card vagueChaleur = new Card(Card.TypeCarte.VAGUE_CHALEUR);
            this.addCard(vagueChaleur);
        }
        // Tempête se déchaine !
        for (int i = 1; i <= 3 ; i++) {
            Card tempete = new Card(Card.TypeCarte.TEMPETE);
            this.addCard(tempete);
        }

        // === Vent qui souffle ===

        // DROITE
        for (int i = 1; i <= 3; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 1, Direction.DROITE);
            this.addCard(temp);
        }
        for (int i = 1; i <= 2; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 2, Direction.DROITE);
            this.addCard(temp);
        }
        Card souffleDroite = new Card(Card.TypeCarte.SOUFFLE, 3, Direction.DROITE);
        this.addCard(souffleDroite);

        // GAUCHE
        for (int i = 1; i <= 3; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 1, Direction.GAUCHE);
            this.addCard(temp);
        }
        for (int i = 1; i <= 2; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 2, Direction.GAUCHE);
            this.addCard(temp);
        }
        Card souffleGauche = new Card(Card.TypeCarte.SOUFFLE, 3, Direction.GAUCHE);
        this.addCard(souffleGauche);

        // BAS
        for (int i = 1; i <= 3; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 1, Direction.BAS);
            this.addCard(temp);
        }
        for (int i = 1; i <= 2; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 2, Direction.BAS);
            this.addCard(temp);
        }
        Card souffleBas = new Card(Card.TypeCarte.SOUFFLE, 3, Direction.BAS);
        this.addCard(souffleBas);

        // HAUT
        for (int i = 1; i <= 3; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 1, Direction.HAUT);
            this.addCard(temp);
        }
        for (int i = 1; i <= 2; i++) {
            Card temp = new Card(Card.TypeCarte.SOUFFLE, 2, Direction.HAUT);
            this.addCard(temp);
        }
        Card souffleHaut = new Card(Card.TypeCarte.SOUFFLE, 3, Direction.HAUT);
        this.addCard(souffleHaut);
    }

    /**
     * Méthode auxiliaire qui initialise un deck d'Equipement.
     */
    public void initDeckEquipement() {
        // Jetpack
        for (int i = 1; i <= 3; i++) {
            Card temp = new Card(Card.TypeCarte.EQUIPEMENT_JETPACK);
            this.addCard(temp);
        }
        // Blaster
        for (int i = 1; i <= 3; i++) {
            Card temp = new Card(Card.TypeCarte.EQUIPEMENT_BLASTER);
            this.addCard(temp);
        }
        // Bouclier Solaire
        for (int i = 1; i <= 2; i++) {
            Card temp = new Card(Card.TypeCarte.EQUIPEMENT_BOUCLIER);
            this.addCard(temp);
        }
        // Vision
        for (int i = 1; i <= 2; i++) {
            Card temp = new Card(Card.TypeCarte.EQUIPEMENT_VISION);
            this.addCard(temp);
        }
    }

    /**
     * Méthode indiquant si la pioche est vide.
     * @return true si oui, sinon false.
     */
    public boolean isEmpty() {
        return this.deck.isEmpty();
    }
}
