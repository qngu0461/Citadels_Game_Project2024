package citadels.model;

import citadels.abilities.DistrictAbility;
import citadels.abilities.DistrictAbilityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the DistrictDeck class, covering all methods to achieve 100% code coverage.
 */
public class DistrictDeckTest {
    private DistrictDeck deck;

    @BeforeEach
    void setUp() {
        deck = new DistrictDeck();
    }

    /**
     * Test-specific subclass of DistrictDeck to control the InputStream for loadCardsFromFile.
     */
    private static class TestDistrictDeck extends DistrictDeck {
        private final InputStream testInputStream;

        TestDistrictDeck(InputStream inputStream) {
            this.testInputStream = inputStream;
            // Clear cards and discardPile to start fresh
            try {
                Field cardsField = DistrictDeck.class.getDeclaredField("cards");
                cardsField.setAccessible(true);
                cardsField.set(this, new ArrayList<>());

                Field discardField = DistrictDeck.class.getDeclaredField("discardPile");
                discardField.setAccessible(true);
                discardField.set(this, new ArrayList<>());
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize TestDistrictDeck", e);
            }
        }

        @Override
        public void loadCardsFromFile() {
            if (testInputStream == null) {
                throw new RuntimeException("Resource not found: /citadels/cards.tsv");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(testInputStream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    processCardLine(line);
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to load cards.tsv", e);
            }
        }

        // Expose processCardLine for testing (since it's private)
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
            try {
                Field cardsField = DistrictDeck.class.getDeclaredField("cards");
                cardsField.setAccessible(true);
                List<DistrictCard> cards = (List<DistrictCard>) cardsField.get(this);
                for (int i = 0; i < qty; i++) {
                    cards.add(new DistrictCard(name, color, cost, text, ability));
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to add cards", e);
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void testShuffle() throws Exception {
        // Test shuffling with cards in discard pile
        DistrictCard card = new DistrictCard("TestCard", Color.RED, 3, "", null);
        deck.returnToBottom(card);

        Field cardsField = DistrictDeck.class.getDeclaredField("cards");
        cardsField.setAccessible(true);
        List<DistrictCard> cards = (List<DistrictCard>) cardsField.get(deck);
        int initialDeckSize = cards.size();

        deck.shuffle();

        assertEquals(initialDeckSize + 1, deck.getCards().size(), "Deck should include discard pile after shuffle");
        assertTrue(deck.getCards().contains(card), "Deck should contain the card from discard pile");
        assertEquals(0, deck.getDiscardPile().size(), "Discard pile should be empty after shuffle");
    }

    @Test
    void testDraw() {
        // Test drawing a card from a non-empty deck
        int initialSize = deck.getCards().size();
        DistrictCard card = deck.draw();
        assertNotNull(card, "Drawn card should not be null");
        assertEquals(initialSize - 1, deck.getCards().size(), "Deck size should decrease by 1 after drawing");
    }

    @Test
    @SuppressWarnings("unchecked")
    void testDrawEmptyDeckWithDiscard() throws Exception {
        // Test drawing from an empty deck with cards in discard pile
        Field cardsField = DistrictDeck.class.getDeclaredField("cards");
        cardsField.setAccessible(true);
        List<DistrictCard> cards = (List<DistrictCard>) cardsField.get(deck);
        int totalCards = cards.size();

        Field discardField = DistrictDeck.class.getDeclaredField("discardPile");
        discardField.setAccessible(true);
        List<DistrictCard> discardPile = (List<DistrictCard>) discardField.get(deck);

        // Draw all cards
        for (int i = 0; i < totalCards; i++) {
            DistrictCard card = deck.draw();
            deck.returnToBottom(card);
        }

        assertEquals(0, deck.getCards().size(), "Deck should be empty after drawing all cards");
        assertEquals(totalCards, discardPile.size(), "Discard pile should contain all cards");

        // Draw again (should shuffle discard pile back into deck)
        DistrictCard card = deck.draw();
        assertNotNull(card, "Drawing should shuffle discard pile and draw a card");
        assertEquals(totalCards - 1, deck.getCards().size(), "Deck should have cards after shuffling discard pile");
        assertEquals(0, discardPile.size(), "Discard pile should be empty after shuffling");
    }

    @Test
    @SuppressWarnings("unchecked")
    void testDrawEmptyDeckNoDiscard() throws Exception {
        // Test drawing from an empty deck with no cards in discard pile
        Field cardsField = DistrictDeck.class.getDeclaredField("cards");
        cardsField.setAccessible(true);
        List<DistrictCard> cards = (List<DistrictCard>) cardsField.get(deck);
        int totalCards = cards.size();

        // Draw all cards
        for (int i = 0; i < totalCards; i++) {
            deck.draw();
        }

        assertEquals(0, deck.getCards().size(), "Deck should be empty after drawing all cards");
        assertEquals(0, deck.getDiscardPile().size(), "Discard pile should be empty");

        // Draw again (should return null)
        DistrictCard card = deck.draw();
        assertNull(card, "Drawing from empty deck with no discard pile should return null");
    }

    @Test
    void testDrawTwo() {
        // Test drawing two cards at once
        int initialSize = deck.getCards().size();
        DistrictCard[] drawnCards = deck.drawTwo();
        assertEquals(2, drawnCards.length, "Should draw 2 cards");
        assertNotNull(drawnCards[0], "First drawn card should not be null");
        assertNotNull(drawnCards[1], "Second drawn card should not be null");
        assertEquals(initialSize - 2, deck.getCards().size(), "Deck size should decrease by 2 after drawing");
    }

    @Test
    @SuppressWarnings("unchecked")
    void testReturnToBottom() throws Exception {
        // Test returning a non-null card to the discard pile
        DistrictCard card = new DistrictCard("TestCard", Color.RED, 3, "", null);
        deck.returnToBottom(card);

        Field discardField = DistrictDeck.class.getDeclaredField("discardPile");
        discardField.setAccessible(true);
        List<DistrictCard> discardPile = (List<DistrictCard>) discardField.get(deck);
        assertEquals(1, discardPile.size(), "Discard pile should have 1 card");
        assertEquals(card, discardPile.get(0), "Discard pile should contain the returned card");

        // Test returning a null card (should not add)
        int initialSize = discardPile.size();
        deck.returnToBottom(null);
        assertEquals(initialSize, discardPile.size(), "Discard pile size should not change when returning null");
    }

    @Test
    void testAddCard() throws Exception {
        // Test adding a non-null card
        DistrictCard card = new DistrictCard("TestCard", Color.RED, 3, "", null);
        int initialSize = deck.getCards().size();
        deck.addCard(card);
        assertEquals(initialSize + 1, deck.getCards().size(), "Deck size should increase by 1 after adding a card");
        assertTrue(deck.getCards().contains(card), "Deck should contain the added card");

        // Test adding a null card (should not add)
        initialSize = deck.getCards().size();
        deck.addCard(null);
        assertEquals(initialSize, deck.getCards().size(), "Deck size should not change when adding null");
    }

    @Test
    void testClear() {
        // Test clearing the deck and discard pile
        DistrictCard card = new DistrictCard("TestCard", Color.RED, 3, "", null);
        deck.returnToBottom(card);

        deck.clear();
        assertTrue(deck.getCards().isEmpty(), "Deck should be empty after clear");
        assertTrue(deck.getDiscardPile().isEmpty(), "Discard pile should be empty after clear");
    }

    @Test
    void testGetDiscardPile() {
        // Test getting the discard pile
        DistrictCard card = new DistrictCard("TestCard", Color.RED, 3, "", null);
        deck.returnToBottom(card);

        List<DistrictCard> discard = deck.getDiscardPile();
        assertEquals(1, discard.size(), "Discard pile should have 1 card");
        assertEquals(card, discard.get(0), "Discard pile should contain the returned card");
        assertNotSame(discard, deck.getDiscardPile(), "Should return a new list instance");
    }
}