package citadels.model;

import citadels.abilities.CharacterAbility;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the Citadels game. This is an abstract class that
 * supports both human and AI players.
 */
public abstract class Player {
    protected final int id;
    protected final Game game;
    protected List<DistrictCard> hand;
    protected List<DistrictCard> city;
    protected int gold;
    protected CharacterCard character;
    protected boolean assassinated;
    protected int districtsBuiltThisTurn;
    protected int buildLimit;
    protected boolean hasPerformedSpecialAction;
    protected boolean hasTakenTurn; // Flag to track whether the player has completed their turn

    /**
     * Constructs a new player with the given ID and game reference.
     *
     * @param id the ID of the player
     * @param game the game instance this player belongs to
     */
    public Player(int id, Game game) {
        this.id = id;
        this.game = game;
        this.hand = new ArrayList<>();
        this.city = new ArrayList<>();
        this.gold = 0;
        this.character = null;
        this.assassinated = false;
        this.districtsBuiltThisTurn = 0;
        this.buildLimit = 1;
        this.hasPerformedSpecialAction = false;
        this.hasTakenTurn = false; // Initialized by default as not having completed the turn
    }

    /**
     * Prompts the player to choose a character from the available options.
     *
     * @param available the list of available characters
     * @return the chosen character
     */
    public abstract CharacterCard chooseCharacter(List<CharacterCard> available);

    /**
     * Executes the player's turn, including triggering the character ability.
     */
    public void takeTurn() {
        districtsBuiltThisTurn = 0;
        hasPerformedSpecialAction = false;
        if (character != null) {
            CharacterAbility ability = character.getAbility();
            if (ability != null) {
                ability.execute(this, game, character);
            }
        }
        hasTakenTurn = true; // Mark the turn as completed after takeTurn
    }

    /**
     * Attempts to build a district from the player's hand at the specified index.
     *
     * @param index The 1-based index of the card in hand to build.
     * @return true if the district was successfully built; false otherwise.
     */
    public boolean buildDistrict(int index) {
        // Validate index range
        if (index < 1 || index > hand.size()) {
            System.out.println("Invalid index. Please select a card between 1 and " + hand.size() + ".");
            return false;
        }

        // Check if build limit for the turn has been reached
        if (districtsBuiltThisTurn >= buildLimit) {
            System.out.println("You have reached the build limit for this turn (" + buildLimit + " districts).");
            return false;
        }

        // Prevent building duplicate districts unless player has the Quarry and respects the limit
        DistrictCard card = hand.get(index - 1);
        boolean hasQuarry = city.stream().anyMatch(c -> c.getName().equals("Quarry"));
        long duplicateCount = city.stream().filter(d -> d.getName().equals(card.getName())).count();

        if (duplicateCount > 0) { // Attempting to build a duplicate
            if (!hasQuarry) {
                System.out.println("You cannot build a duplicate district unless you have the Quarry district.");
                return false;
            }
            if (duplicateCount >= 2) { // Already have two of this district
                System.out.println("You cannot build more than one duplicate district with Quarry.");
                return false;
            }
        }

        // Apply Factory discount if conditions are met
        int cost = card.getCost();
        if (city.stream().anyMatch(d -> d.getName().equals("Factory")) && card.getColor() == Color.PURPLE && !card.getName().equals("Factory")) {
            cost = Math.max(1, cost - 1);
        }

        // Check if player has enough gold
        if (gold < cost) {
            System.out.println("You cannot afford to build this building. It costs " + cost + " gold, but you have " + gold + " gold.");
            return false;
        }

        // Prevent building more than 8 districts
        if (city.size() >= 8) {
            System.out.println("Your city is already complete with 8 districts. You cannot build more.");
            return false;
        }
        if(game.isDebugMode())
            System.out.println("DEBUG: Before building " + card.getName() + ", Player " + id + " has " + gold + " gold.");

        // Build the district
        gold -= cost;
        city.add(card);
        hand.remove(index - 1);
        System.out.println("Built " + card.getName() + " [" + card.getColor() + card.getCost() + "]");
        districtsBuiltThisTurn++;
        if(game.isDebugMode())
            System.out.println("DEBUG: After building " + card.getName() + ", Player " + id + " has " + gold + " gold.");

        // Track this district if it's the last round
        if (game.isLastRound()) {
            game.addDistrictBuiltLastRound(card);
        }
        return true;
    }

    /**
     * Sets the assassination status of the player.
     *
     * @param assassinated true if the player was assassinated; false otherwise.
     */
    public void setAssassinated(boolean assassinated) {
        this.assassinated = assassinated;
    }

    /**
     * Returns whether the player has been assassinated.
     *
     * @return true if assassinated; false otherwise.
     */
    public boolean isAssassinated() {
        return assassinated;
    }

    /**
     * Resets the player's turn-related state at the end of each round.
     */
    public void resetTurnState() {
        districtsBuiltThisTurn = 0;
        buildLimit = 1;
        hasPerformedSpecialAction = false;
        hasTakenTurn = false; // Reset trạng thái lượt khi kết thúc vòng TURN
    }

    /**
     * Returns the player's unique identifier.
     *
     * @return the player ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Returns a copy of the player's hand.
     *
     * @return list of district cards in hand.
     */
    public List<DistrictCard> getHand() {
        return new ArrayList<>(hand);
    }

    /**
     * Returns a copy of the player's built city.
     *
     * @return list of district cards in the city.
     */
    public List<DistrictCard> getCity() {
        return new ArrayList<>(city);
    }

    /**
     * Adds a district to the player's city.
     *
     * @param card the district card to add.
     */
    public void addCardToCity(DistrictCard card) {
        city.add(card);
    }

    /**
     * Clears all districts from the player's city.
     */
    public void clearCity() {
        city.clear();
    }

    /**
     * Returns the amount of gold the player has.
     *
     * @return current gold.
     */
    public int getGold() {
        return gold;
    }

    /**
     * Returns the character currently assigned to the player.
     *
     * @return the player's character card.
     */
    public CharacterCard getCharacter() {
        return character;
    }

    /**
     * Assigns a character to the player.
     *
     * @param character the character card to assign.
     */
    public void setCharacter(CharacterCard character) {
        this.character = character;
    }

    /**
     * Adds or subtracts gold from the player's total.
     * Gold cannot be negative.
     *
     * @param amount the amount of gold to adjust by.
     */
    public void addGold(int amount) {
        this.gold += amount;
        if (this.gold < 0) this.gold = 0;
    }

    /**
     * Adds a card to the player's hand.
     *
     * @param card the district card to add.
     */

    public void addCardToHand(DistrictCard card) {
        hand.add(card);
    }

    /**
     * Sets the maximum number of districts the player can build this turn.
     *
     * @param limit the build limit.
     */
    public void setBuildLimit(int limit) {
        this.buildLimit = limit;
    }

    /**
     * Gets the current build limit.
     *
     * @return the build limit.
     */
    public int getBuildLimit() {
        return buildLimit;
    }

    /**
     * Returns how many districts the player has built this turn.
     *
     * @return number of districts built.
     */
    public int getDistrictsBuiltThisTurn() {
        return districtsBuiltThisTurn;
    }

    /**
     * Sets the number of districts built this turn.
     *
     * @param districtsBuiltThisTurn number to set.
     */
    public void setDistrictsBuiltThisTurn(int districtsBuiltThisTurn) {
        this.districtsBuiltThisTurn = districtsBuiltThisTurn;
    }

    /**
     * Clears all cards from the player's hand.
     */
    public void clearHand() {
        this.hand.clear();
    }

    /**
     * Adds multiple cards to the player's hand.
     *
     * @param cards the list of district cards to add.
     */
    public void addCardsToHand(List<DistrictCard> cards) {
        this.hand.addAll(cards);
    }

    /**
     * Removes a specific district from the player's city.
     *
     * @param district the district card to remove.
     */
    public void removeDistrictFromCity(DistrictCard district) {
        this.city.remove(district);
    }

    /**
     * Adds multiple districts to the player's city.
     *
     * @param cards the list of district cards to add.
     */
    public void addCardsToCity(List<DistrictCard> cards) {
        this.city.addAll(cards);
    }

    /**
     * Returns whether the player has performed their special action this turn.
     *
     * @return true if the player has performed the special action; false otherwise.
     */
    public boolean hasPerformedSpecialAction() {
        return hasPerformedSpecialAction;
    }

    /**
     * Sets whether the player has performed their special action this turn.
     *
     * @param performed true if the player has performed the action; false otherwise.
     */
    public void setPerformedSpecialAction(boolean performed) {
        this.hasPerformedSpecialAction = performed;
    }

    /**
     * Returns whether the player has completed their turn.
     *
     * @return true if the player has taken their turn; false otherwise.
     */
    public boolean hasTakenTurn() {
        return hasTakenTurn;
    }

    /**
     * Sets whether the player has completed their turn.
     *
     * @param takenTurn true if the player has taken their turn; false otherwise.
     */
    public void setTakenTurn(boolean takenTurn) {
        this.hasTakenTurn = takenTurn;
    }
}