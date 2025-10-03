package citadels.abilities;

import citadels.model.DistrictCard;
import citadels.model.Player;
import citadels.model.Game;

/**
 * Interface for special abilities of district cards in Citadels game.
 */
public interface DistrictAbility {
    /**
     * Executes the districts's ability during a player's turn.
     *
     * @param player the player using the ability
     * @param game the game instance
     * @param card the district card with this ability
     */
    void execute(Player player, Game game, DistrictCard card);

    /**
     * Calculates bonus points at the end of the game.
     *
     * @param player the player who owns this district
     * @param game the game instance
     * @param card the district card with this ability
     * @return the bonus points
     */
    int calculateBonus(Player player, Game game, DistrictCard card);

    /**
     * Performs a specific action related to the districts' ability
     *
     * @param player the player performing the action
     * @param game the game instance
     * @param card the district card with this ability
     * @param action the action to perform (e.g. "place" for Museum)
     * @param params additional paramters for the action
     * @return true if the action was successful, false otherwise
     */

    boolean performAction(Player player, Game game, DistrictCard card, String action, Object... params);
}