package citadels.model;

import citadels.abilities.DistrictAbility;
import citadels.abilities.DistrictAbilityFactory;


import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Represents the deck of district cards used in the Citadels game.
 */
public class DistrictDeck implements Deck<DistrictCard>{
    private final List<DistrictCard> cards;
    private final List<DistrictCard> discardPile;

    /** Constructs a new DistrictDeck and loads cards from the resource file. */
    public DistrictDeck() {
        cards = new ArrayList<>();
        discardPile = new ArrayList<>();
        loadCardsFromFile();
    }

    /**
     * Loads district cards from the resource file {@code cards.tsv}.
     * Each line defines a card with name, quantity, color, cost, and optional ability text.
     */
    public void loadCardsFromFile() {
        try (InputStream is = getClass().getResourceAsStream("/citadels/cards.tsv");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                if (is == null) {
                    throw new RuntimeException("Resource not found: /citadels/cards.tsv");
                }
                String line;
                while ((line = reader.readLine()) != null){
                    processCardLine(line);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to load cards.tsv", e);
            }
    }

    /**
     * Processes a single line from the {@code cards.tsv} file.
     *
     * @param line the tab-separated values representing a card definition
     */
    private void processCardLine(String line) {
        String[] parts = line.split("\t");
        if (parts.length < 4) {
            return;
        }
        String name = parts[0];
        int qty;
        try {
            qty = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            return;
        }
        Color color;
        try {
            color = Color.fromString(parts[2]);
        } catch (IllegalArgumentException e) {
            return;
        }
        int cost;
        try {
            cost = Integer.parseInt(parts[3]);
        } catch (NumberFormatException e) {
            return;
        }
        String text = parts.length > 4 ? parts[4] : "";
        DistrictAbility ability = color == Color.PURPLE ? DistrictAbilityFactory.createAbility(name) : null;
        for (int i = 0; i < qty; i++) {
            cards.add(new DistrictCard(name, color, cost, text, ability));
        }
    }

    /**
     * Shuffles the deck, including any cards in the discard pile.
     */
    @Override
    public void shuffle() {
        cards.addAll(discardPile);
        discardPile.clear();
        Collections.shuffle(cards);
    }

    /**
     * Draws the top card from the deck.
     *
     * @return the drawn card, or {@code null} if the deck is empty after shuffling
     */
    @Override
    public DistrictCard draw() {
        if (cards.isEmpty()) {
            shuffle();
            if (cards.isEmpty()) {
                return null;
            }
        }
        return cards.remove(0);
    }

    /**
     * Returns a card to the discard pile (bottom of the deck).
     *
     * @param card the district card to return
     */
    @Override
    public void returnToBottom(DistrictCard card) {
        if (card != null) {
            discardPile.add(card);
        }
    }

    /**
     * Returns a copy of the current draw pile.
     *
     * @return the list of cards in the draw pile
     */
    @Override
    public List<DistrictCard> getCards() {
        return new ArrayList<>(cards);
    }

    /** Removes all cards from both the draw and discard piles. */
    @Override
    public void clear() {
        cards.clear();
        discardPile.clear();
    }

    /**
     * Adds a card directly to the draw pile.
     *
     * @param card the card to add
     */
    @Override
    public void addCard(DistrictCard card) {
        if (card != null) {
            cards.add(card);
        }
    }

    /**
     * Draws two cards from the deck.
     *
     * @return an array of two district cards (either or both may be {@code null})
     */
    public DistrictCard[] drawTwo() {
        DistrictCard[] result = new DistrictCard[2];
        result[0] = draw();
        result[1] = draw();
        return result;
    }

    /**
     * Returns a copy of the discard pile.
     *
     * @return the list of discarded cards
     */
    public List<DistrictCard> getDiscardPile() {
        return new ArrayList<>(discardPile);
    }

}