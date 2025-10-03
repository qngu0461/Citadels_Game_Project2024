package citadels.model;

import citadels.abilities.CharacterAbility;

/**
 * Represents a character card in Citadels game.
 */
public class CharacterCard {
    private final CharacterType type;
    private final CharacterAbility ability;

    /**
     * Constructs a new CharacterCard with the specified type and ability.
     *
     * @param type The type of the character.
     * @param ability The special ability of the character.
     */
    public CharacterCard(CharacterType type, CharacterAbility ability) {
        this.type = type;
        this.ability = ability;
    }

    /**
     * Returns the type of the character.
     *
     * @return The character type.
     */
    public CharacterType getType() {
        return type;
    }

    /**
     * Returns the name of the character in title case.
     *
     * @return The character's display name.
     */
    public String getName() {
        return type.getName();
    }

    /**
     * Returns the turn order rank of the character.
     *
     * @return The character's rank.
     */
    public int getRank() {
        return type.getRank();
    }

    /**
     * Returns the logic object for the character's special ability.
     *
     * @return The character's ability.
     */
    public CharacterAbility getAbility() {
        return ability;
    }

    /**
     * Returns the color associated with the character, if applicable.
     * Only King, Bishop, Merchant, and Warlord have associated colors.
     *
     * @return The character's color, or null if not applicable.
     */
    public Color getCharacterColor() {
        switch (type) {
            case KING:
                return Color.YELLOW; // Noble
            case BISHOP:
                return Color.BLUE; // Religious
            case MERCHANT:
                return Color.GREEN; // Trade
            case WARLORD:
                return Color.RED; // Military
            default:
                return null; // Architect, Assassin, Thief, Magician
        }
    }
}