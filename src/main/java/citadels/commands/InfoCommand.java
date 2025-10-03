package citadels.commands;

import citadels.model.Game;
import citadels.model.Player;
import citadels.model.DistrictCard;
import citadels.model.CharacterType;

/**
 * Handles the info command to display information about cards or characters.
 */
public class InfoCommand {
    private final Player player;
    private final Game game;

    /**
     * Creates a new InfoCommand.
     *
     * @param player the current player
     * @param game   the current game instance
     */
    public InfoCommand(Player player, Game game) {
        this.player = player;
        this.game = game;
    }

    /**
     * Executes the info command. Displays information about a card in the player's hand
     * (by index) or a character (by name).
     *
     * @param parts the input command split into parts
     * @return true if the command was processed successfully
     */
    public boolean execute(String[] parts) {
        if (parts.length != 2) {
            System.out.println("Invalid format. Use: info <index or name> (e.g., 'info 1' for a card, 'info King' for a character)");
            return true;
        }

        String param = parts[1].trim();

        //Try to parse as an index (info <H>)
        try {
            int index = Integer.parseInt(param) - 1;
            if (index < 0 || index >= player.getHand().size()) {
                System.out.println("Invalid card index. Use a number between 1 and " + player.getHand().size() + ".");
                return true;
            }
            DistrictCard card = player.getHand().get(index);
            System.out.println("Card: " + card.getName());
            System.out.println("Type: " + card.getColor().toString().toLowerCase());
            System.out.println("Cost: " + card.getCost());
            System.out.println("Points: " + card.getPoints());

            // Display Ability if card have (usually Purple cards)
            if (card.getText() != null && !card.getText().isEmpty()) {
                System.out.println("Ability: " + card.getText());
            }
            return true;
        } catch (NumberFormatException e) {
            // If not a number, treat as a character name (info <name>)
            CharacterType characterType = CharacterType.fromName(param);
            if (characterType == null) {
                System.out.println("Invalid character name. Available characters: Assassin, Thief, Magician, King, Bishop, Merchant, Architect, Warlord");
                return true;
            }
            System.out.println("Info for " + characterType.getName() + ": " + characterType.getAbility());
            return true;
        }
    }
}
