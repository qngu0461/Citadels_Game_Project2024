package citadels.model;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GenericDeckTest {

    @Test
    void testAddCardAndGetCards() {
        Deck<String> deck = new GenericDeck<>();
        deck.addCard("Ace");
        deck.addCard("King");
        deck.addCard("Queen");
        List<String> cards = deck.getCards();
        assertEquals(3, cards.size());
        assertTrue(cards.contains("Ace"));
        assertTrue(cards.contains("King"));
        assertTrue(cards.contains("Queen"));
    }

    @Test
    void testDrawRemovesAndReturnsFirstItem() {
        Deck<Integer> deck = new GenericDeck<>();
        deck.addCard(10);
        deck.addCard(20);
        deck.addCard(30);
        assertEquals(10, deck.draw());
        assertEquals(20, deck.draw());
        assertEquals(30, deck.draw());
        assertNull(deck.draw()); // Now empty
    }

    @Test
    void testReturnToBottomAddsToDeck() {
        Deck<String> deck = new GenericDeck<>();
        deck.addCard("A");
        deck.addCard("B");
        String drawn = deck.draw();
        assertEquals("A", drawn);
        deck.returnToBottom("Z");
        List<String> cards = deck.getCards();
        assertEquals(2, cards.size());
        assertEquals("B", cards.get(0));
        assertEquals("Z", cards.get(1));
    }

    @Test
    void testReturnToBottomIgnoresNull() {
        Deck<String> deck = new GenericDeck<>();
        deck.addCard("X");
        deck.returnToBottom(null);
        assertEquals(1, deck.getCards().size());
    }

    @Test
    void testAddCardNullIgnored() {
        Deck<String> deck = new GenericDeck<>();
        deck.addCard(null);
        assertTrue(deck.getCards().isEmpty());
    }

    @Test
    void testShuffleChangesOrder() {
        Deck<Integer> deck = new GenericDeck<>();
        for (int i = 1; i <= 100; i++) deck.addCard(i);
        List<Integer> before = deck.getCards();
        deck.shuffle();
        List<Integer> after = deck.getCards();
        // Not always fails, but very unlikely to be the same
        assertNotEquals(before, after, "Deck order should change after shuffle (possible false negative)");
    }

    @Test
    void testClearEmptiesDeck() {
        Deck<Double> deck = new GenericDeck<>();
        deck.addCard(3.14);
        deck.addCard(2.71);
        deck.clear();
        assertTrue(deck.getCards().isEmpty());
    }

    @Test
    void testGetCardsReturnsDefensiveCopy() {
        Deck<String> deck = new GenericDeck<>();
        deck.addCard("Alpha");
        List<String> list = deck.getCards();
        list.clear();
        assertEquals(1, deck.getCards().size(), "getCards should return a defensive copy");
    }

    @Test
    void testDrawFromEmptyDeckReturnsNull() {
        Deck<String> deck = new GenericDeck<>();
        assertNull(deck.draw());
    }

    @Test
    void testToStringForDebug() {
        Deck<String> deck = new GenericDeck<>();
        deck.addCard("Hello");
        deck.addCard("World");
        assertTrue(deck.toString().contains("Hello"));
        assertTrue(deck.toString().contains("World"));
    }
}
