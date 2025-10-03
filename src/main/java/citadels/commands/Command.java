package citadels.commands;

/**
 * Represents the commands a human player can execute in the Citadels gane.
 */
public enum Command {
    T("t", "Process turns - proceed to the next sequence in the game, eg the next computer player makes their turn"),
    HAND("hand", "Display the cards in your hand and the amount of gold you have"),
    GOLD("gold", "Display the amount of gold of a player. Usage: gold [playerId]"),
    BUILD("build", "Builds a district from your hand. A player cannot have duplicate buildings in their city. Usage: build <index>"),
    CITADEL("citadel", "Display the districts in a player's city. Usage: citadel [playerId]"),
    LIST("list", "Alias for citadel"),
    CITY("city", "Alias for citadel"),
    ACTION("action", "Gives info about your character's special action. For example, Magician can do 'action swap <player number>' to swap hands, or 'action redraw <id1, id2, ...>' to discard and redraw cards (ids are positions in hand)."),
    INFO("info", "Gives information about a character or purple building in your hand. Usage: info <index or name>"),
    END("end", "Ends your turn. Displays: You ended your turn"),
    ALL("all", "Display info about all players, including number of cards in hand, gold, and districts built in their city"),
    SAVE("save", "Saves the current game state to a JSON file. Usage: save <filename>"),
    LOAD("load", "Loads a game state from a file. Usage: load <filename>"),
    DEBUG("debug", "Toggles debug mode, where the hand of computer-controlled players will be visible on their turn in a debug message"),
    HELP("help", "Display this help message");

    private final String keyword;
    private final String description;

    /**
     * Creates a command with the given keyword and description.
     *
     * @param keyword the command keyword
     * @param description the description of the command
     */
    Command(String keyword, String description) {
        this.keyword = keyword;
        this.description = description;
    }

    /**
     * Gets the keyword of the command.
     *
     * @return the command keyword
     */
    public String getKeyword() {
        return keyword;
    }

    /**
     * Gets the description of the command.
     *
     * @return the command description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Converts a String to a command enum value.
     *
     * @param input the string representation of the command
     * @return the corresponding Command enum value, or null if invalid
     */
    public static Command fromString(String input) {
        for (Command command : Command.values()) {
            if (command.keyword.equalsIgnoreCase(input)) {
                return command;
            }
        }
        return null;
    }
}
