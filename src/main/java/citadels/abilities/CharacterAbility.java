package citadels.abilities;

import citadels.model.Player;
import citadels.model.Game;
import citadels.model.CharacterCard;

/**
 * Interface the special abilities of character cards in the Citadels game.
 */
public interface CharacterAbility {
    /**
     * Executes the character's special ability.
     *
     * @param player the player using the ability
     * @param game   the game instance
     * @param card   the character card with this ability
     */
    void execute(Player player, Game game, CharacterCard card);
}
