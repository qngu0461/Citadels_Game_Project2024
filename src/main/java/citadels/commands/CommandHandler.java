package citadels.commands;

import citadels.model.Game;
import citadels.model.Player;
import citadels.model.DistrictCard;
import citadels.model.CharacterType;
import citadels.model.HumanPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles command processing for the human player using Command enum.
 */
public class CommandHandler {
    private final Player player;
    private final Game game;
    private final BuildCommand buildCommand;
    private final CitadelCommand citadelCommand;
    private final InfoCommand infoCommand;
    private final SaveCommand saveCommand;
    private final LoadCommand loadCommand;

    /**
     * Creates a new CommandHandler for the given player and game.
     *
     * @param player the current human player
     * @param game the current game instance
     */
    public CommandHandler(Player player, Game game) {
        this.player = player;
        this.game = game;
        this.buildCommand = new BuildCommand(player, game);
        this.citadelCommand = new CitadelCommand(player, game);
        this.infoCommand = new InfoCommand(player, game);
        this.saveCommand = new SaveCommand(game);
        this.loadCommand = new LoadCommand(game);
    }

    /**
     * Handles a player input command and executes the corresponding action.
     *
     * @param input the command entered by the player
     * @return true to continue the turn, or false to end it
     */
    public boolean handleCommand(String input) {
        if (input == null || input.trim().isEmpty()) {
            System.out.println("Invalid command. Type 'help' for available commands.");
            return true;
        }
        String[] parts = input.trim().toLowerCase().split("\\s+");
        Command command = Command.fromString(parts[0]);
        if (command == null) {
            System.out.println("Unknown command: " + parts[0] + ". Type 'help' for available commands.");
            return true;
        }
        switch (command) {
            case T:
                return true; // 't' is handled by Game, just return true to continue
            case HAND:
                displayHand();
                return true;
            case GOLD:
                System.out.println("You have " + player.getGold() + " gold.");
                return true;
            case BUILD:
                return buildCommand.execute(parts);
            case CITADEL:
            case LIST:
            case CITY:
                return citadelCommand.execute(parts);
            case ACTION:
                return handleActionCommand(parts);
            case INFO:
                return infoCommand.execute(parts);
            case END:
                System.out.println("You ended your turn.");
                return false; // End turn
            case ALL:
                displayAllPlayers();
                return true;
            case SAVE:
                return saveCommand.execute(parts);
            case LOAD:
                return loadCommand.execute(parts);
            case DEBUG:
                game.toggleDebugMode();
                return true;
            case HELP:
                displayHelp();
                return true;
            default:
                System.out.println("Command not implemented: " + command.getKeyword());
                return true;
        }
    }

    /**
     * Processes the 'action' command during the turn phase.
     *
     * @param parts the command input split into parts
     * @return true to continue the turn, false only if the turn should end
     */
    private boolean handleActionCommand(String[] parts) {
        if (game.getCurrentPhase() != Game.GamePhase.TURN) {
            System.out.println("You can only perform actions during the Turn Phase.");
            return true;
        }
        if (player.getCharacter() == null) {
            System.out.println("You must choose a character before using the action command.");
            return true;
        }
        if (game.getCurrentTurnRank() != player.getCharacter().getRank()) {
            System.out.println("It is not your turn to perform actions.");
            return true;
        }
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Handling action command: " + String.join(" ", parts));
        }

        if (parts.length < 2) {
            System.out.println("Invalid action command. Use: action <action> [parameters] (e.g., 'action redraw 1,2' or 'action swap 2').");
            return true;
        }

        String action = parts[1];
        if ((action.equals("destroy") || action.equals("swap") || action.equals("redraw")) && player.hasPerformedSpecialAction()) {
            System.out.println("You have already performed a character ability this turn (" + action + ").");
            return true;
        }

        System.out.println("Special action for " + player.getCharacter().getName() + ":");
        switch (player.getCharacter().getType()) {
            case ASSASSIN:
//                System.out.println("You already chose a character to kill at the start of your turn.");
                break;
            case THIEF:
//                System.out.println("You already chose a character to steal from at the start of your turn.");
                break;
            case MAGICIAN:
                if (action.equals("swap") || action.equals("redraw")) {
                    System.out.println("You may do 'action swap <player number>' to swap your hand with the given player (e.g., 'action swap 2').");
                    System.out.println("Or 'action redraw <id1,id2,...>' to discard and redraw cards (e.g., 'action redraw 1,2').");
                    return handleMagicianAction(parts);
                }
                break;
            case WARLORD:
                if (action.equals("destroy")) {
                    System.out.println("You may do 'action destroy <player number> <district index>' to destroy a district (e.g., 'action destroy 2 1').");
                    return handleWarlordAction(parts);
                }
                break;
        }

        boolean hasDistrictAction = player.getCity().stream().anyMatch(d -> d.getAbility() != null);
        if (hasDistrictAction) {
            return handleDistrictAction(parts);
        } else {
            System.out.println("No special action available for this character, and you have no districts with abilities.");
            return true;
        }
    }

    /**
     * Handles the 'swap' action for the Magician character.
     *
     * @param parts the command input split into parts
     * @return true if the swap was valid and completed; false otherwise
     */
    private boolean handleSwap(String[] parts) {
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Handling swap action: " + String.join(" ", parts));
            System.out.println("DEBUG: Before swap - Player " + player.getId() + " hand: " + player.getHand().stream()
                    .map(DistrictCard::getName).collect(Collectors.joining(", ")));
            try {
                System.out.println("DEBUG: Before swap - Target hand: " + game.getPlayers().stream()
                        .filter(p -> p.getId() == Integer.parseInt(parts[2])).findFirst()
                        .map(p -> p.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", ")))
                        .orElse("N/A"));
            } catch (Exception e) {
                System.out.println("DEBUG: Unable to display target hand");
            }
        }

        if (parts.length != 3) {
            System.out.println("Use: action swap <player number>");
            return false;
        }

        try {
            int playerId = Integer.parseInt(parts[2]);
            Player target = game.getPlayers().stream().filter(p -> p.getId() == playerId).findFirst().orElse(null);
            if (target == null) {
                System.out.println("Player " + playerId + " does not exist.");
                return false;
            }
            if (target == player) {
                System.out.println("You cannot swap hands with yourself.");
                return false;
            }
            if (player.isAssassinated()) {
                System.out.println("You cannot swap cards while assassinated.");
                return false;
            }
            if (target.isAssassinated()) {
                System.out.println("Cannot swap with assassinated player.");
                return false;
            }
            if (player.getHand().isEmpty() && target.getHand().isEmpty()) {
                System.out.println("Both players have empty hands. No swap performed.");
                return false;
            }
            if (player.getHand().isEmpty()) {
                System.out.println("Your hand is empty, but you received " + target.getHand().size() + " cards from Player " + playerId + ".");
            } else if (target.getHand().isEmpty()) {
                System.out.println("Player " + playerId + " has an empty hand, but received " + player.getHand().size() + " cards from you.");
            }
            List<DistrictCard> playerHand = new ArrayList<>(player.getHand());
            List<DistrictCard> targetHand = new ArrayList<>(target.getHand());
            player.clearHand();
            target.clearHand();
            player.addCardsToHand(targetHand);
            target.addCardsToHand(playerHand);
            if (!player.getHand().isEmpty() && !targetHand.isEmpty()) {
                System.out.println("Swapped hands with Player " + playerId + ".");
            }

            System.out.println("Your hand after swap: " + (player.getHand().isEmpty() ? "empty" :
                    player.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
            System.out.println("Player " + playerId + "'s hand after swap: " + (target.getHand().isEmpty() ? "empty" :
                    target.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
            if (game.isDebugMode()) {
                System.out.println("DEBUG: After swap - Player " + player.getId() + " hand: " + (player.getHand().isEmpty() ? "empty" :
                        player.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                System.out.println("DEBUG: After swap - Player " + playerId + " hand: " + (target.getHand().isEmpty() ? "empty" :
                        target.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
            }
            return true; // Return true if swap was successful
        } catch (NumberFormatException e) {
            System.out.println("Use: action swap <player number>");
            return false;  // Return false if input is not a valid number
        }
    }

    /**
     * Handles the 'redraw' action, allowing the player to discard selected cards
     * and draw the same number of new cards from the deck.
     *
     * @param parts the command input split into parts
     * @return true if the redraw was successful; false otherwise
     */
    private boolean handleRedraw(String[] parts) {
        // Debug output before processing
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Handling redraw action: " + String.join(" ", parts));
            System.out.println("DEBUG: Before redraw - Player hand: " + player.getHand().stream()
                    .map(DistrictCard::getName).collect(Collectors.joining(", ")));
        }

        if (parts.length != 3) {
            System.out.println("Invalid command format. Use: action redraw <id1,id2,...> (e.g., 'action redraw 1,2')");
            return false;
        }

        if (player.getHand().isEmpty()) {
            System.out.println("Cannot redraw: You have no cards in hand to discard.");
            return false;
        }

        // Peek to ensure the deck is not empty
        DistrictCard testDraw = game.getDistrictDeck().draw();
        if (testDraw == null) {
            System.out.println("Cannot redraw: Deck is empty.");
            return false;
        }
        game.getDistrictDeck().returnToBottom(testDraw);

        String[] cardIds = parts[2].replace(" ", "").split(",");
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Parsed card indices for redraw: " + String.join(", ", cardIds));
        }
        List<Integer> toDiscard = new ArrayList<>();

        try {
            for (String id : cardIds) {
                int index = Integer.parseInt(id) - 1;
                if (index < 0 || index >= player.getHand().size()) {
                    System.out.println("Invalid card index: " + (index + 1) + ". Valid indices are 1 to " + player.getHand().size() + ".");
                    return false;
                }
                if (!toDiscard.contains(index)) {
                    toDiscard.add(index);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid command format. Use: action redraw <id1,id2,...> (e.g., 'action redraw 1,2')");
            return false;
        }

        List<DistrictCard> discardedCards = new ArrayList<>();
        Collections.sort(toDiscard, Collections.reverseOrder());
        List<DistrictCard> currentHand = new ArrayList<>(player.getHand());
        for (int index : toDiscard) {
            DistrictCard card = currentHand.get(index);
            discardedCards.add(card);
            currentHand.remove(index);
            if (game.isDebugMode()) {
                System.out.println("DEBUG: Removed card at index " + (index + 1) + ": " + card.getName());
            }
        }

        player.clearHand();
        player.addCardsToHand(currentHand);

        List<DistrictCard> newCards = new ArrayList<>();
        for (int i = 0; i < discardedCards.size(); i++) {
            DistrictCard card = game.getDistrictDeck().draw();
            if (card == null) {
                // Not enough cards in deck; restore previous state
                for (DistrictCard tempCard : newCards) {
                    game.getDistrictDeck().returnToBottom(tempCard);
                }
                player.addCardsToHand(discardedCards);
                System.out.println("Not enough cards in deck to redraw. Need " + discardedCards.size() + " cards. Cards restored.");
                return false;
            }
            newCards.add(card);
        }

        for (DistrictCard card : discardedCards) {
            game.getDistrictDeck().returnToBottom(card);
            if (game.isDebugMode()) {
                System.out.println("DEBUG: Discarded card: " + card.getName());
            }
        }

        int cardsRedrawn = 0;
        for (DistrictCard card : newCards) {
            player.addCardToHand(card); // Thêm thẻ mới vào cuối danh sách
            cardsRedrawn++;
            if (game.isDebugMode()) {
                System.out.println("DEBUG: Drew new card: " + card.getName());
            }
        }

        System.out.println("Discarded: " + discardedCards.stream().map(DistrictCard::getName).collect(Collectors.joining(", ")));
        System.out.println("Drew: " + newCards.stream().map(DistrictCard::getName).collect(Collectors.joining(", ")));
        System.out.println("Redrew " + cardsRedrawn + " cards.");
        if (game.isDebugMode()) {
            System.out.println("DEBUG: After redraw - Player hand: " + player.getHand().stream()
                    .map(DistrictCard::getName).collect(Collectors.joining(", ")));
        }
        return true; // Return true if redraw successfully
    }

    /**
     * Handles the Magician's special actions: 'swap' or 'redraw'.
     *
     * @param parts Command input split into parts.
     * @return true to indicate the command was processed, regardless of success
     */
    private boolean handleMagicianAction(String[] parts) {
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Handling Magician action: " + String.join(" ", parts));
        }

        if (parts.length < 2) {
            System.out.println("Invalid action for Magician. Use 'swap' or 'redraw' (e.g., 'action swap 2' or 'action redraw 1,2').");
            return true;
        }

        String action = parts[1];
        boolean actionPerformed = false;
        if (action.equals("swap")) {
            actionPerformed = handleSwap(parts);
        } else if (action.equals("redraw")) {
            actionPerformed = handleRedraw(parts);
        } else {
            System.out.println("Invalid action for Magician. Use 'swap' or 'redraw' (e.g., 'action swap 2' or 'action redraw 1,2').");
            return true;
        }

        // Mark special action as performed only if the action was successful
        if (actionPerformed) {
            player.setPerformedSpecialAction(true);
        }
        return true;
    }

    /**
     * Destroys a district from the target player's city if allowed by game rules.
     *
     * @param target  the player whose district is targeted
     * @param district the district to destroy
     * @param cost     the gold cost to destroy the district
     * @return true if the district was successfully destroyed; false otherwise
     */
    private boolean destroyDistrict(Player target, DistrictCard district, int cost) {
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Attempting to destroy district: " + district.getName() + " of Player " + target.getId() + " with cost: " + cost);
            System.out.println("DEBUG: Target city before destroy: " + target.getCity().stream()
                    .map(DistrictCard::getName).collect(Collectors.joining(", ")));
        }

        if (district.getName().equals("Keep")) {
            System.out.println("Cannot destroy Keep.");
            return false;
        }
        if (player.getGold() < cost) {
            System.out.println("Need " + cost + " gold, have " + player.getGold() + ".");
            return false;
        }
        if (target.getCity().size() >= 8) {
            System.out.println("Cannot destroy: Player " + target.getId() + "'s city is complete.");
            return false;
        }
        if (target.getCharacter() != null && target.getCharacter().getType() == CharacterType.BISHOP && !target.isAssassinated()) {
            System.out.println("Player " + target.getId() + " is protected as Bishop.");
            return false;
        }
        player.addGold(-cost);
        target.removeDistrictFromCity(district);
        System.out.println("Destroyed " + district.getName() + " from Player " + target.getId() + " for " + cost + " gold.");

        // Notify players with Graveyard to act
        for (Player p : game.getPlayers()) {
            if (p != player && p.getCity().stream().anyMatch(d -> d.getName().equals("Graveyard"))) {
                if (p instanceof HumanPlayer) {
                    System.out.println("Player " + p.getId() + ", use 'action graveyard' to take " + district.getName() + " for 1 gold.");
                } else if (p.getGold() >= 1) {
                    p.getCity().stream()
                            .filter(d -> d.getName().equals("Graveyard"))
                            .findFirst()
                            .ifPresent(d -> d.getAbility().performAction(p, game, d, "graveyard", district));
                }
            }
        }

        System.out.println("Player " + target.getId() + "'s city after destroy: " + (target.getCity().isEmpty() ? "empty" :
                target.getCity().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Target city after destroy: " + (target.getCity().isEmpty() ? "empty" :
                    target.getCity().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
        }
        return true; // Return true if destruction is successful
    }

    /**
     * Handles the Warlord's special action: destroying a district.
     *
     * @param parts the command arguments, expected format: action destroy <player number> <district index>
     * @return true if the command was processed (regardless of success), false otherwise
     */
    private boolean handleWarlordAction(String[] parts) {
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Handling Warlord action: " + String.join(" ", parts));
        }


        if (parts.length != 4 || !parts[1].equals("destroy")) {
            System.out.println("Use: action destroy <player number> <district index>");
            return true;
        }
        if (player.isAssassinated()) {
            System.out.println("Cannot destroy while assassinated.");
            return true;
        }

        try {
            int playerId = Integer.parseInt(parts[2]);
            int districtId = Integer.parseInt(parts[3]);
            Player target = game.getPlayers().stream().filter(p -> p.getId() == playerId).findFirst().orElse(null);
            if (target == null || target == player || target.getCity().isEmpty() || districtId < 1 || districtId > target.getCity().size()) {
                System.out.println("Invalid player or district index.");
                return true;
            }
            DistrictCard district = target.getCity().get(districtId - 1);
            int cost = calculateDestroyCost(target, district);
            if (game.isDebugMode()) {
                System.out.println("DEBUG: Calculated destroy cost: " + cost + " for district: " + district.getName());
            }

            // Mark the action as performed only if destruction succeeds
            if (destroyDistrict(target, district, cost)) {
                player.setPerformedSpecialAction(true);
            }
            return true;
        } catch (NumberFormatException e) {
            System.out.println("Use: action destroy <player number> <district index>");
            return true;
        }
    }

    /**
     * Calculates the gold cost to destroy a given district card, factoring in the presence of the Great Wall.
     *
     * @param target   the player who owns the district
     * @param district the district card to be destroyed
     * @return the destroy cost, always at least 0
     */
    private int calculateDestroyCost(Player target, DistrictCard district) {
        if (game.isDebugMode()) {
            System.out.println("DEBUG: Calculating destroy cost for district: " + district.getName() + " of Player " + target.getId());
        }

        int cost = district.getCost() - 1;

        // If target has the Great Wall, increase the cost by 1 unless it is the Great Wall itself
        if (target.getCity().stream().anyMatch(d -> d.getName().equals("Great Wall")) && !district.getName().equals("Great Wall")) {
            cost++;
        }
        return Math.max(0, cost);
    }

    /**
     * Displays the current gold and hand of the player in a readable format.
     */
    private void displayHand() {
        System.out.println("You have " + player.getGold() + " gold. Cards in hand:");
        if (player.getHand().isEmpty()) {
            System.out.println("No cards in hand.");
            return;
        }
        for (int i = 0; i < player.getHand().size(); i++) {
            DistrictCard card = player.getHand().get(i);
            System.out.println((i + 1) + ". " + card.getName() + " (" + card.getColor().toString().toLowerCase() + "), cost: " + card.getCost());
        }
    }

    /**
     * Displays the current state of all players, including their card count, gold, and built city.
     * Marks the current player with "(you)".
     */
    private void displayAllPlayers() {
        for (Player p : game.getPlayers()) {
            StringBuilder output = new StringBuilder();
            output.append("Player ").append(p.getId());

            // Indicate if this player is the current player
            if (p.getId() == player.getId()) {
                output.append(" (you)");
            }
            output.append(": cards=").append(p.getHand().size())
                    .append(" gold=").append(p.getGold())
                    .append(" city=");
            if (p.getCity().isEmpty()) {
                output.append("-");
            } else {
                output.append(p.getCity().stream()
                        .map(card -> card.getName() + " [" + card.getColor().toString().toLowerCase() + card.getCost() + "]")
                        .collect(Collectors.joining(", ")));
            }
            System.out.println(output.toString());
        }
    }

    /**
     * Handles execution of district-specific actions based on user input.
     *
     * @param parts The parsed user input split into parts.
     * @return True to continue the turn, false only if the turn should end.
     */
    private boolean handleDistrictAction(String[] parts) {
        if (parts.length < 2) {
            displayDistrictActions();
            return true;
        }

        String action = parts[1];
        DistrictCard district = findDistrictForAction(action);
        if (district == null) {
            System.out.println("Invalid action or no suitable district found. Available actions:");
            displayDistrictActions();
            return true;
        }
        return executeDistrictAction(district, action, parts);
    }



    /**
     * Displays all available district actions for the player.
     */
    private void displayDistrictActions() {
        boolean hasActions = false;
        for (DistrictCard district : player.getCity()) {
            if (district.getAbility() != null) {
                hasActions = true;
                String name = district.getName().toLowerCase();

                // Provide specific instructions for each unique district ability
                if (name.equals("laboratory")) {
                    System.out.println("Laboratory: 'action discard <index>' to discard a card and receive 1 gold (e.g., 'action discard 1' to discard the first card in your hand).");
                } else if (name.equals("museum")) {
                    System.out.println("Museum: 'action place <index>' to place a card under the Museum for bonus points (e.g., 'action place 1' to place the first card in your hand).");
                } else if (name.equals("smithy")) {
                    System.out.println("Smithy: 'action smithy' to pay 2 gold and draw 3 cards.");
                } else if (name.equals("haunted city")) {
                    System.out.println("Haunted City: 'action haunted <color>' to choose a color for victory points (e.g., 'action haunted red').");
                } else if (name.equals("lighthouse")) {
                    System.out.println("Lighthouse: 'action lighthouse <index>' to choose a card from the deck (e.g., 'action lighthouse 3').");
                } else if (name.equals("armory")) {
                    System.out.println("Armory: 'action armory <player number> <district index>' to destroy a district by sacrificing Armory (e.g., 'action armory 2 1').");
                } else if (name.equals("bell tower")) {
                    System.out.println("Bell Tower: 'action belltower' to announce the game ends after a player builds their 7th district.");
                }
            }
        }
        if (!hasActions) {
            System.out.println("You have no districts with special actions available.");
        }
    }

    /**
     * Finds a district in the player's city that can perform the specified action.
     *
     * @param action the action command entered by the player.
     * @return the matching district card, or null if none match.
     */
    private DistrictCard findDistrictForAction(String action) {
        return player.getCity().stream()
                .filter(d -> d.getAbility() != null && canPerformAction(d, action))
                .findFirst()
                .orElse(null);
    }

    /**
     * Checks whether the given district supports the specified action.
     *
     * @param district the district card to check.
     * @param action the action name.
     * @return true if the district supports the action; false otherwise.
     */
    private boolean canPerformAction(DistrictCard district, String action) {
        return (district.getName().equals("Laboratory") && action.equals("discard")) ||
                (district.getName().equals("Museum") && action.equals("place")) ||
                (district.getName().equals("Smithy") && action.equals("smithy")) ||
                (district.getName().equals("Haunted City") && action.equals("haunted")) ||
                (district.getName().equals("Graveyard") && action.equals("graveyard")) ||
                (district.getName().equals("Lighthouse") && action.equals("lighthouse")) ||
                (district.getName().equals("Armory") && action.equals("armory")) ||
                (district.getName().equals("Bell Tower") && action.equals("belltower"));
    }

    /**
     * Executes a district action once matched and validated.
     *
     * @param district the district card performing the action.
     * @param action the action string provided by the player.
     * @param parts the full command split into parts.
     * @return true if the action was executed or handled; false otherwise.
     */
    private boolean executeDistrictAction(DistrictCard district, String action, String[] parts) {
        switch (action) {
            case "discard":
                return handleDiscard(parts, district);
            case "place":
                return handlePlace(parts, district);
            case "smithy":
                return handleSmithy(parts, district);
            case "haunted":
                return handleHaunted(parts, district);
            case "graveyard":
                System.out.println("Graveyard can only be used when a district is destroyed by the Warlord.");
                return true;
            case "lighthouse":
                return handleLighthouse(parts, district);
            case "armory":
                return handleArmory(parts, district);
            case "belltower":
                return handleBellTower(parts, district);
            default:
                System.out.println("Invalid action for this district.");
                return true;
        }
    }

    /**
     * Handles the 'discard' action for the Laboratory district.
     *
     * @param parts the parsed command arguments.
     * @param district the Laboratory district card.
     * @return true after handling the action, whether successful or not.
     */
    private boolean handleDiscard(String[] parts, DistrictCard district) {
        if (parts.length != 3) {
            System.out.println("Invalid command format. Use: action discard <index> (e.g., 'action discard 1')");
            return true;
        }

        try {
            int index = Integer.parseInt(parts[2]) - 1;
            if (player.getHand().isEmpty()) {
                System.out.println("Cannot use Laboratory: You have no cards in hand to discard.");
                return true;
            }

            if (index < 0 || index >= player.getHand().size()) {
                System.out.println("Invalid card index. Use a number between 1 and " + player.getHand().size() + " (e.g., 'action discard 1').");
                return true;
            }

            DistrictCard card = player.getHand().get(index);
            return district.getAbility().performAction(player, game, district, "discard", card);
        } catch (NumberFormatException e) {
            System.out.println("Invalid command format. Use: action discard <index> (e.g., 'action discard 1')");
            return true;
        }
    }

    /**
     * Handles the 'place' action for the Museum district.
     *
     * @param parts the parsed command arguments.
     * @param district the Museum district card.
     * @return true after handling the action, whether successful or not.
     */
    private boolean handlePlace(String[] parts, DistrictCard district) {
        if (parts.length != 3) {
            System.out.println("Invalid command format. Use: action place <index> (e.g., 'action place 1')");
            return true;
        }

        try {
            int index = Integer.parseInt(parts[2]) - 1;
            if (player.getHand().isEmpty()) {
                System.out.println("Cannot use Museum: You have no cards in hand to place.");
                return true;
            }

            if (index < 0 || index >= player.getHand().size()) {
                System.out.println("Invalid card index. Use a number between 1 and " + player.getHand().size() + " (e.g., 'action place 1').");
                return true;
            }

            DistrictCard card = player.getHand().get(index);
            return district.getAbility().performAction(player, game, district, "place", card);
        } catch (NumberFormatException e) {
            System.out.println("Invalid command format. Use: action place <index> (e.g., 'action place 1')");
            return true;
        }
    }

    /**
     * Handles the 'smithy' action, allowing the player to pay 2 gold and draw 3 cards.
     *
     * @param parts the parsed command arguments.
     * @param district the Smithy district card.
     * @return true after handling the action.
     */
    private boolean handleSmithy(String[] parts, DistrictCard district) {
        if (parts.length != 2) {
            System.out.println("Invalid command format. Use: action smithy");
            return true;
        }

        return district.getAbility().performAction(player, game, district, "smithy");
    }

    /**
     * Handles the 'haunted' action for Haunted City, setting a color for bonus points.
     *
     * @param parts the parsed command arguments.
     * @param district the Haunted City district card.
     * @return true after handling the action.
     */
    private boolean handleHaunted(String[] parts, DistrictCard district) {
        if (parts.length != 3) {
            System.out.println("Invalid command format. Use: action haunted <color> (e.g., 'action haunted red')");
            return true;
        }

        return district.getAbility().performAction(player, game, district, "haunted", parts[2]);
    }

    /**
     * Handles the 'lighthouse' action, allowing a player to choose a specific card from a small draw pool.
     *
     * @param parts the parsed command arguments.
     * @param district the Lighthouse district card.
     * @return true after handling the action.
     */
    private boolean handleLighthouse(String[] parts, DistrictCard district) {
        if (parts.length != 3) {
            System.out.println("Invalid command format. Use: action lighthouse <index> (e.g., 'action lighthouse 3')");
            return true;
        }

        try {
            int index = Integer.parseInt(parts[2]) - 1;
            return district.getAbility().performAction(player, game, district, "lighthouse", index);
        } catch (NumberFormatException e) {
            System.out.println("Invalid command format. Use: action lighthouse <index> (e.g., 'action lighthouse 3')");
            return true;
        }
    }

    /**
     * Handles the 'armory' action, allowing a player to destroy another player's district.
     *
     * @param parts the parsed command arguments.
     * @param district the Armory district card.
     * @return true after handling the action.
     */
    private boolean handleArmory(String[] parts, DistrictCard district) {
        if (parts.length != 4) {
            System.out.println("Invalid command format. Use: action armory <player number> <district index> (e.g., 'action armory 2 1')");
            return true;
        }

        try {
            int playerId = Integer.parseInt(parts[2]);
            int districtIndex = Integer.parseInt(parts[3]);
            return district.getAbility().performAction(player, game, district, "armory", playerId, districtIndex);
        } catch (NumberFormatException e) {
            System.out.println("Invalid command format. Use: action armory <player number> <district index> (e.g., 'action armory 2 1')");
            return true;
        }
    }

    /**
     * Handles the Bell Tower action by validating input and executing the district's ability.
     *
     * @param parts the command input split into parts
     * @param district the Bell Tower district card
     * @return true if the action was handled (valid or invalid); false is never returned
     */
    private boolean handleBellTower(String[] parts, DistrictCard district) {
        if (parts.length != 2) {
            System.out.println("Invalid command format. Use: action belltower");
            return true;
        }

        return district.getAbility().performAction(player, game, district, "belltower");
    }

    /**
     * Displays a formatted table of all available commands and their descriptions.
     */
    public static void displayHelp() {
        int maxKeywordLength = 0;
        for (Command cmd : Command.values()) {
            maxKeywordLength = Math.max(maxKeywordLength, cmd.getKeyword().length());
        }
        maxKeywordLength = Math.max(maxKeywordLength, "Command".length());
        int descriptionWidth = 80;

        System.out.println("Available Commands:");
        System.out.println("+" + "-".repeat(maxKeywordLength + 2) + "+" + "-".repeat(descriptionWidth + 2) + "+");
        System.out.printf("| %-" + maxKeywordLength + "s | %-" + descriptionWidth + "s |\n", "Command", "Description");
        System.out.println("+" + "-".repeat(maxKeywordLength + 2) + "+" + "-".repeat(descriptionWidth + 2) + "+");

        for (Command cmd : Command.values()) {
            String keyword = cmd.getKeyword();
            String description = cmd.getDescription();
            List<String> descriptionLines = wrapText(description, descriptionWidth);
            System.out.printf("| %-" + maxKeywordLength + "s | %-" + descriptionWidth + "s |\n",
                    keyword, descriptionLines.isEmpty() ? "" : descriptionLines.get(0));
            for (int i = 1; i < descriptionLines.size(); i++) {
                System.out.printf("| %-" + maxKeywordLength + "s | %-" + descriptionWidth + "s |\n",
                        "", descriptionLines.get(i));
            }
            System.out.println("+" + "-".repeat(maxKeywordLength + 2) + "+" + "-".repeat(descriptionWidth + 2) + "+");
        }
    }

    /**
     * Wraps a string into lines of text that fit within a specified width.
     *
     * @param text the input string to wrap
     * @param maxWidth the maximum width for each line
     * @return a list of wrapped lines
     */
    private static List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }

        StringBuilder currentLine = new StringBuilder();
        String[] words = text.split(" ");
        for (String word : words) {
            if (currentLine.length() + word.length() + (currentLine.length() > 0 ? 1 : 0) > maxWidth) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder();
            }
            if (currentLine.length() > 0) {
                currentLine.append(" ");
            }
            currentLine.append(word);
        }
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        return lines;
    }

}