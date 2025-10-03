package citadels.model;

import citadels.abilities.CharacterAbilityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the CharacterDeck class, covering all methods to achieve 100% code coverage.
 */
public class CharacterDeckTest {
    private CharacterDeck deck;

    @BeforeEach
    void setUp() {
        deck = new CharacterDeck();
    }

    @Test
    void testInitializeDeck() {
        // Test that the deck is initialized with 8 character cards
        assertEquals(8, deck.getCards().size(), "Deck should have 8 character cards");
        assertTrue(deck.getCards().stream().anyMatch(card -> card.getType() == CharacterType.ASSASSIN),
                "Deck should contain Assassin");
        assertTrue(deck.getCards().stream().anyMatch(card -> card.getType() == CharacterType.WARLORD),
                "Deck should contain Warlord");
    }

    @Test
    void testShuffle() {
        // Test that shuffling changes the order of cards
        CharacterDeck deck2 = new CharacterDeck();
        deck.shuffle();
        assertNotEquals(deck.getCards(), deck2.getCards(), "Shuffling should change card order");
    }

    @Test
    void testDraw() {
        // Test drawing a card from a non-empty deck
        int initialSize = deck.getCards().size();
        CharacterCard card = deck.draw();
        assertNotNull(card, "Drawn card should not be null");
        assertEquals(initialSize - 1, deck.getCards().size(), "Deck size should decrease by 1 after drawing");
    }

    @Test
    void testDrawEmptyDeck() {
        // Test drawing from an empty deck
        for (int i = 0; i < 8; i++) {
            deck.draw();
        }
        assertNull(deck.draw(), "Drawing from empty deck should return null");
    }

    @Test
    void testSetAndGetStolenCharacter() {
        // Test setting and getting the stolen character (used by Thief)
        CharacterCard stolen = new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING));
        deck.setStolenCharacter(stolen);
        assertEquals(stolen, deck.getStolenCharacter(), "Stolen character should be set correctly");
        deck.resetStolen();
        assertNull(deck.getStolenCharacter(), "Stolen character should be reset to null");
    }

    @Test
    void testGetCardByRank() {
        // Test retrieving a card by rank (found case)
        CharacterCard card = deck.getCardByRank(1);
        assertEquals(CharacterType.ASSASSIN, card.getType(), "Rank 1 should return Assassin");
    }

    @Test
    void testGetCardByRankNotFound() {
        // Test retrieving a card by rank when it's not in the deck (creates new card)
        // First, remove all cards with rank 1 (Assassin)
        deck.getCards().removeIf(card -> card.getRank() == 1);
        CharacterCard card = deck.getCardByRank(1);
        assertEquals(CharacterType.ASSASSIN, card.getType(), "Rank 1 should create a new Assassin card");
    }

    @Test
    void testGetCardByRankInvalidRank() {
        // Test retrieving a card with an invalid rank (should throw ArrayIndexOutOfBoundsException)
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> deck.getCardByRank(0),
                "Rank 0 should throw ArrayIndexOutOfBoundsException");
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> deck.getCardByRank(9),
                "Rank 9 should throw ArrayIndexOutOfBoundsException");
    }

    @Test
    void testAddCard() {
        // Test adding a non-null card
        CharacterCard card = new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING));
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
    void testReturnToBottom() {
        // Test returning a non-null card to the bottom
        CharacterCard card = new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING));
        int initialSize = deck.getCards().size();
        deck.returnToBottom(card);
        assertEquals(initialSize + 1, deck.getCards().size(), "Deck size should increase by 1 after returning a card");
        assertEquals(card, deck.getCards().get(deck.getCards().size() - 1), "Card should be at the bottom of the deck");

        // Test returning a null card (should not add)
        initialSize = deck.getCards().size();
        deck.returnToBottom(null);
        assertEquals(initialSize, deck.getCards().size(), "Deck size should not change when returning null");
    }

    @Test
    void testClear() {
        // Test clearing the deck and resetting faceDownDiscard and stolenCharacter
        CharacterCard stolen = new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING));
        CharacterCard discard = new CharacterCard(CharacterType.THIEF, CharacterAbilityFactory.createAbility(CharacterType.THIEF));
        deck.setStolenCharacter(stolen);
        deck.setFaceDownDiscard(discard);

        deck.clear();
        assertTrue(deck.getCards().isEmpty(), "Deck should be empty after clear");
        assertNull(deck.getFaceDownDiscard(), "Face-down discard should be null after clear");
        assertNull(deck.getStolenCharacter(), "Stolen character should be null after clear");
    }

    @Test
    void testSetAndGetFaceDownDiscard() {
        // Test setting and getting the face-down discard card
        CharacterCard discard = new CharacterCard(CharacterType.THIEF, CharacterAbilityFactory.createAbility(CharacterType.THIEF));
        deck.setFaceDownDiscard(discard);
        assertEquals(discard, deck.getFaceDownDiscard(), "Face-down discard should be set correctly");
    }
}