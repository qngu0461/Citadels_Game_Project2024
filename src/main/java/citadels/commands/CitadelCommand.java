package citadels.commands;

import citadels.model.Game;
import citadels.model.Player;
import citadels.model.DistrictCard;

import java.util.stream.Collectors;

/**
 * Handles the citadel command to display districts in a player's city.
 */
public class CitadelCommand {
    private final Player player;
    private final Game game;

    /**
     * Creates a new CitadelCommand.
     *
     * @param player the current player
     * @param game the game instance
     */
    public CitadelCommand(Player player, Game game) {
        this.player = player;
        this.game = game;
    }

    /**
     * Executes the citadel command.
     *
     * @param parts the command split into parts
     * @return true if the command was handled
     */
    public boolean execute(String[] parts) {
        if (parts.length == 1) {
            displayCity(player);
        } else if (parts.length == 2) {
            try {
                int playerId = Integer.parseInt(parts[1]);
                Player target = game.getPlayers().stream()
                        .filter(p -> p.getId() == playerId)
                        .findFirst()
                        .orElse(null);
                if (target == null) {
                    System.out.println("Invalid player ID.");
                    return true;
                }
                displayCity(target);
            } catch (NumberFormatException e) {
                System.out.println("Invalid player ID. Use: citadel [playerId");
                return true;
            }
        } else {
            System.out.println("Invalid command format. Use: citadel [playerId]");
            return true;
        }
        return true;
    }

    /**
     * Prints the list of districts built by the specified player.
     *
     * @param target the player whose city to display
     */
    private void displayCity(Player target) {
        StringBuilder output = new StringBuilder();
        output.append("Player ").append(target.getId());
        if (target.getId() == player.getId()) {
            output.append(" (you) ");
        }
        output.append(" has built: ");
        if (target.getCity().isEmpty()) {
            output.append("\n -");
            System.out.println(output.toString());
        } else {
            System.out.println(output.toString());
            for (int i = 0; i < target.getCity().size(); i++) {
                DistrictCard card = target.getCity().get(i);
                System.out.println("  " + (i + 1) + ". " + card.getName() + " [" + card.getColor().toString().toLowerCase() + card.getCost() + "]");
            }
        }
    }
}
