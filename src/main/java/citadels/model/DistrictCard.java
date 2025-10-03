package citadels.model;

import citadels.abilities.DistrictAbility;

/**
 * Represents a district card in the Citadels game.
 */
public class DistrictCard {
    private final String name;
    private final Color color;
    private final int cost;
    private int points;
    private final String text;
    private final DistrictAbility ability;

    /**
     * Constructs a new DistrictCard with the specified properties.
     *
     * @param name the name of the district
     * @param color the color of the district
     * @param cost the cost to build the district in gold
     * @param text the description of the district's special ability
     * @param ability the special ability of the district (null if none)
     */
    public DistrictCard(String name, Color color, int cost, String text, DistrictAbility ability) {
        this.name = name;
        this.color = color;
        this.cost = cost;
        this.points = cost;
        this.text = text != null ? text : "";
        this.ability = ability;

        // Dragon Gate and University are worth 8 points regardless of build cost
        if (name.equals("Dragon Gate") || name.equals("University")) {
            this.points = 8;
        }
    }

    /**
     * Returns the name of the district.
     *
     * @return the district name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the name of the district.
     *
     * @return the district name
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns the cost to build the district.
     *
     * @return the build cost in gold
     */
    public int getCost() {
        return cost;
    }

    /**
     * Returns the point value of the district.
     *
     * @return the district's point value
     */
    public int getPoints() {
        return points;
    }

    /**
     * Gets the text description of the district's special ability.
     *
     * @return the district's special ability text
     */
    public String getText() {
        return text;
    }

    /**
     * Returns the logic handler for the district's ability.
     *
     * @return the district's ability, or {@code null} if none.
     */
    public DistrictAbility getAbility() {
        return ability;
    }

    /**
     * Checks whether this district card is equal to another object.
     * Two district cards are equal if they have the same name.
     *
     * @param o the object to compare
     * @return {@code true} if the cards have the same name; {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DistrictCard)) {
            return false;
        }
        DistrictCard that = (DistrictCard) o;
        return name.equals(that.name);
    }

    /**
     * Returns a string representation of the district.
     *
     * @return the formatted string like "Castle [yellow4]".
     */
    @Override
    public String toString() {
        return name + " [" + color + cost + "]";
    }
}