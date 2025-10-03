package citadels.commands;

import citadels.model.Game;
import citadels.model.Player;

/**
 * Command for building a district from the player's hand.
 */
public class BuildCommand {
    private final Player player;
    private final Game game;

    /**
     * Constructs a BuildCommand.
     *
     * @param player the player executing the command
     * @param game the current game state
     */
    public BuildCommand(Player player, Game game) {
        this.player = player;
        this.game = game;
    }

    /**
     * Executes the build command.
     *
     * @param parts the command input split into parts
     * @return true if the command was processed
     */
    public boolean execute(String[] parts) {
        if (parts.length != 2) {
            System.out.println("Invalid command format. Use: build <index>");
            return true;
        }

        try {
            int index = Integer.parseInt(parts[1]);
            boolean success = player.buildDistrict(index);
            if (success) {
                System.out.println("Built successfully.");
            }
            return true; // Always return true to avoid ending the turn prematurely
        } catch (NumberFormatException e) {
            System.out.println("Invalid index. Please enter a number.");
            return true;
        }
    }
}
