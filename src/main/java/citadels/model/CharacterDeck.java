package citadels.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import citadels.abilities.CharacterAbilityFactory;

/**
 * Represents a deck of character cards in the Citadels game.
 * Handles character selection, shuffling, discarding, and tracking stolen characters.
 */
public class CharacterDeck implements Deck<CharacterCard> {
    private List<CharacterCard> cards;
    private CharacterCard faceDownDiscard;
    private CharacterCard stolenCharacter;

    /** Constructs and initializes the character deck with all 8 character cards. */
    public CharacterDeck() {
        cards = new ArrayList<>();
        initializeDeck();
        faceDownDiscard = null;
        stolenCharacter = null;
    }

    /** Initializes the deck with one card for each character type and assigns their abilities. */
    private void initializeDeck() {
        for (CharacterType type : CharacterType.values()) {
            cards.add(new CharacterCard(type, CharacterAbilityFactory.createAbility(type)));
        }
    }

    /** Shuffles the character deck. */
    @Override
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Draws the top card from the deck.
     *
     * @return the drawn card, or {@code null} if the deck is empty
     */
    @Override
    public CharacterCard draw() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.remove(0);
    }

    /**
     * Adds a card to the deck.
     *
     * @param card the character card to add
     */
    @Override
    public void addCard(CharacterCard card) {
        if (card != null) {
            cards.add(card);
        }
    }

    /**
     * Returns a copy of the current cards in the deck.
     *
     * @return the list of cards in the deck
     */
    @Override
    public List<CharacterCard> getCards() {
        return new ArrayList<>(cards);
    }

    /**
     * Puts a card at the bottom of the deck.
     *
     * @param card the character card to return
     */
    @Override
    public void returnToBottom(CharacterCard card) {
        if (card != null) {
            cards.add(card);
        }
    }

    /** Clears the deck and resets discarded and stolen character tracking. */
    @Override
    public void clear() {
        cards.clear();
        faceDownDiscard = null;
        stolenCharacter = null;
    }

    /**
     * Retrieves a card in the deck by its rank.
     *
     * @param rank the rank of the character (1–8)
     * @return the matching character card or a newly constructed one if not found (fallback)
     */
    public CharacterCard getCardByRank(int rank) {
        for (CharacterCard card : cards) {
            if (card.getRank() == rank) {
                return card;
            }
        }
        return new CharacterCard(
                CharacterType.values()[rank - 1],
                CharacterAbilityFactory.createAbility(CharacterType.values()[rank - 1]));
    }


    /**
     * Sets the face-down discarded character.
     *
     * @param card The discarded character.
     */
    public void setFaceDownDiscard(CharacterCard card) {
        this.faceDownDiscard = card;
    }

    /**
     * Returns the discarded face-down character card.
     *
     * @return the face-down discard
     */
    public CharacterCard getFaceDownDiscard() {
        return faceDownDiscard;
    }

    /**
     * Sets the stolen character.
     *
     * @param character the stolen character card
     */
    public void setStolenCharacter(CharacterCard character) {
        this.stolenCharacter = character;
    }

    /**
     * Returns the character currently marked as stolen.
     *
     * @return the stolen character card
     */
    public CharacterCard getStolenCharacter() {
        return stolenCharacter;
    }

    /** Clears the stolen character state. */
    public void resetStolen() {
        this.stolenCharacter = null;
    }
}