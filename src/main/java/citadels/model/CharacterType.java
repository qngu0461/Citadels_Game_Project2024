package citadels.model;

/**
 * Enum representing the character types in Citadels.
 * Each character has a unique rank that determines their turn order.
 */
public enum CharacterType {
    ASSASSIN(1, "Select another character to kill. The killed character loses their turn."),
    THIEF(2, "Select another character to rob (not Assassin or killed character). Takes all their gold when their turn comes."),
    MAGICIAN(3, "Can exchange hands with another player or discard and redraw cards (once per turn)."),
    KING(4, "Gains 1 gold per yellow (noble) district and receives the crown to choose first next round."),
    BISHOP(5, "Gains 1 gold per blue (religious) district. Their buildings cannot be destroyed by the Warlord unless killed by the Assassin."),
    MERCHANT(6, "Gains 1 gold per green (trade) district and gains 1 extra gold."),
    ARCHITECT(7, "Gains 2 extra district cards and can build up to 3 districts per turn."),
    WARLORD(8, "Gains 1 gold per red (military) district. Can destroy one district by paying 1 less gold than its cost. Cannot destroy districts in a city with 8 or more districts.");

    private final int rank;
    private final String ability;

    /**
     * Constructs a character type with a specific rank and ability.
     *
     * @param rank the character's turn order rank
     * @param ability the ability description
     */
    CharacterType(int rank, String ability) {
        this.rank = rank;
        this.ability = ability;
    }

    /**
     * Returns the character's turn order rank.
     *
     * @return the character rank (1–8)
     */
    public int getRank() {
        return rank;
    }

    /**
     * Returns the display name of the character (e.g., "Assassin").
     *
     * @return the formatted character name.
     */
    public String getName() {
        return name().substring(0, 1) + name().substring(1).toLowerCase();
    }

    /**
     * Returns the ability description of the character.
     *
     * @return the character's ability
     */
    public String getAbility() {
        return ability;
    }

    /**
     * Returns the character type matching the given name.
     *
     * @param name the character name (case-insensitive)
     * @return the corresponding character type, or {@code null} if not found
     */
    public static CharacterType fromName(String name) {
        for (CharacterType type : values()) {
            if (type.getName().toLowerCase().equals(name.toLowerCase())) {
                return type;
            }
        }
        return null;
    }
}

