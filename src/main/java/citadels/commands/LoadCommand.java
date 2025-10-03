package citadels.commands;

import citadels.model.Game;

/**
 * Handles the load command to load a game state from a JSON file.
 */
public class LoadCommand {
    private final Game game;

    /**
     * Creates a new LoadCommand.
     *
     * @param game the current game instance
     */
    public LoadCommand(Game game) {
        this.game = game;
    }

    /**
     * Executes the load command using the given arguments.
     *
     * @param parts the input command split into parts
     * @return true if the command was processed successfully
     */
    public boolean execute(String[] parts) {
        if (parts.length != 2) {
            System.out.println("Invalid command format. Use: load <filename>");
            return true;
        }

        String filename = parts[1];
        game.getGameState().load(filename);
        return true;
    }
}