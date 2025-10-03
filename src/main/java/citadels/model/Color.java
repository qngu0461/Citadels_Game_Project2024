package citadels.model;

/**
 * Enum representing the colors of district cards in Citadels.
 * Each color has a corresponding lowercase string value.
 */
public enum Color {
    RED("red"),
    YELLOW("yellow"),
    GREEN("green"),
    BLUE("blue"),
    PURPLE("purple");

    private final String value;

    /**
     * Constructs a color with the given lowercase string value.
     *
     * @param value the lowercase string name of the color
     */
    Color(String value) {
        this.value = value;
    }

    /**
     * Returns the lowercase name of this color.
     *
     * @return the lowercase string value
     */
    @Override
    public String toString() {
        return value;
    }

    /**
     * Returns the color constant matching the given string.
     *
     * @param value the string value of the color (case-insensitive)
     * @return the matching color constant
     * @throws IllegalArgumentException if the value is not a valid color
     */
    public static Color fromString(String value) {
        for (Color color : values()) {
            if (color.value.equalsIgnoreCase(value)) {
                return color;
            }
        }
        throw new IllegalArgumentException("Invalid color: " + value);
    }
}