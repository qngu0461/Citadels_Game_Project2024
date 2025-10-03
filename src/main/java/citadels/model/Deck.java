package citadels.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A generic interface for a deck of items, such as cards.
 *
 * @param <T> the type of item in the deck
 */
public interface Deck<T> {

    /**
     * Draws the top item from the deck.
     *
     * @return the drawn item, or {@code null} if the deck is empty
     */
    T draw();

    /** Shuffles the items in the deck randomly. */
    void shuffle();

    /**
     * Adds the given item to the bottom of the deck.
     *
     * @param card the item to add
     */
    void returnToBottom(T card);

    /**
     * Returns a copy of the items currently in the deck.
     *
     * @return a list of items in the deck
     */
    List<T> getCards();

    /** Removes all items from the deck. */
    void clear();

    /**
     * Adds the given item to the deck.
     *
     * @param card the item to add
     */
    void addCard(T card);
}

/**
 * A simple implementation of the {@link Deck} interface using an {@link ArrayList}.
 *
 * @param <T> the type of item in the deck
 */
class GenericDeck<T> implements Deck<T> {
    private final List<T> cards;

    /** Constructs an empty deck. */
    public GenericDeck() {
        this.cards = new ArrayList<>();
    }

    /**
     * Draws the top item from the deck.
     *
     * @return the drawn item, or {@code null}  if the deck is empty.
     */
    @Override
    public T draw() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.remove(0);
    }
    @Override
    public String toString() {
        return cards.toString();
    }

    /** Shuffles the cards randomly. */
    @Override
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Returns an item to the bottom of the deck.
     *
     * @param card the item to return
     */
    @Override
    public void returnToBottom(T card) {
        if (card != null) {
            cards.add(card);
        }
    }

    /**
     * Returns a new list containing the current items in the deck.
     *
     * @return a defensive copy of the deck
     */
    @Override
    public List<T> getCards() {
        return new ArrayList<>(cards);
    }

    /** Removes all items from the deck. */
    @Override
    public void clear() {
        cards.clear();
    }

    /**
     * Adds a non-null item to the deck.
     *
     * @param card the item to add
     */
    @Override
    public void addCard(T card) {
        if (card != null) {
            cards.add(card);
        }
    }
}
