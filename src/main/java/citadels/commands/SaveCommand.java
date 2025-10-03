package citadels.commands;

import citadels.model.Game;

/**
 * Handles the save command to save the current game state to a JSON file.
 */
public class SaveCommand {
    private final Game game;
    private static final String DEFAULT_SAVE_FILE = "last_game.json";

    /**
     * Creates a new SaveCommand.
     *
     * @param game the current game instance
     */
    public SaveCommand(Game game) {
        this.game = game;
    }

    /**
     * Executes the save command using the given arguments.
     * If no filename is specified, saves to a default file.
     *
     * @param parts the input command split into parts
     * @return true if the command was processed successfully
     */
    public boolean execute(String[] parts) {
        String filename;
        if (parts.length != 2) {
            // If no filename is specified, use the default file
            filename = DEFAULT_SAVE_FILE;
            System.out.println("No filename specified. Saving to default file: " + filename);
        } else {
            filename = parts[1];
        }

        game.getGameState().save(filename);
        System.out.println("Game saved to " + filename);
        return true;
    }
}