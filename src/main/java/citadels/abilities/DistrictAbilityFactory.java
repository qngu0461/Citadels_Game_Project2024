package citadels.abilities;

import citadels.model.Color;
import citadels.model.DistrictCard;
import citadels.model.Game;
import citadels.model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Factory for creating district abilities based on district type.
 */
public class DistrictAbilityFactory {

    /**
     * Ability for the Laboratory district.
     *
     * Allows a player to discard one card from their hand to gain one gold.
     */
    public static class LaboratoryAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            // Human players get instructions through the console
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Laboratory district, which allows you to discard 1 card to receive 1 gold.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action discard 1' to discard the first card in your hand and gain 1 gold.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0; // Laboratory does not provide end-game bonus points
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            if (!action.equals("discard") || params.length != 1 || !(params[0] instanceof DistrictCard)) {
                return false;
            }

            DistrictCard toDiscard = (DistrictCard) params[0];
            if (player.getHand().isEmpty()) {
                System.out.println("Cannot use Laboratory: You have no cards in hand to discard.");
                return false;
            }

            if (!player.getHand().contains(toDiscard)) {
                System.out.println("Cannot discard: The selected card is not in your hand.");
                return false;
            }

            // Discard the card and reward gold
            player.getHand().remove(toDiscard);
            game.getDistrictDeck().returnToBottom(toDiscard);
            player.addGold(1);

            System.out.println("Discarded " + toDiscard.getName() + " using Laboratory." +
                    " Received 1 gold. You now have " + player.getGold() + " gold.");
            return true;
        }
    }

    /**
     * Ability for the Museum district.
     *
     * Allows a player to store cards under the Museum for 1 bonus point each at game end.
     */
    public static class MuseumAbility implements DistrictAbility {
        private final List<DistrictCard> cardsUnderMuseum = new ArrayList<>();

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                // Instructions for human players
                System.out.println("You have a Museum district, which allows you to place a card under it for bonus points at the end of the game.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action place 1' to place the first card in your hand under the Museum.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return cardsUnderMuseum.size(); // Each stored card gives 1 bonus point
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            if (!action.equals("place") || params.length != 1 || !(params[0] instanceof DistrictCard)) {
                return false;
            }

            DistrictCard toPlace = (DistrictCard) params[0];
            if (player.getHand().isEmpty()) {
                System.out.println("Cannot use Museum: You have no cards in hand to place.");
                return false;
            }

            if (!player.getHand().contains(toPlace)) {
                System.out.println("Cannot place: The selected card is not in your hand.");
                return false;
            }

            // Store the card under the Museum
            player.getHand().remove(toPlace);
            cardsUnderMuseum.add(toPlace);

            System.out.println("Player " + player.getId() + " placed " + toPlace.getName() +
                    " under the Museum. Current bonus points from Museum: " + cardsUnderMuseum.size() + ".");
            return true;
        }
    }

    /**
     * Smithy district ability.
     *
     * Allows the player to spend 2 gold to draw 3 district cards from the deck.
     */
    public static class SmithyAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            // Show usage instructions to human players
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Smithy district, which allows you to pay 2 gold to draw 3 district cards.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action smithy' to draw 3 cards.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;  // Smithy gives no end-game bonus
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            // Validate action name and parameters
            if (!action.equals("smithy") || params.length != 0) {
                return false;
            }

            // Check for sufficient gold
            if (player.getGold() < 2) {
                System.out.println("Cannot use Smithy: You need 2 gold, but you have " + player.getGold() + ".");
                return false;
            }

            player.addGold(-2); // Pay gold

            // Draw up to 3 cards
            int cardsDrawn = 0;
            for (int i = 0; i < 3; i++) {
                DistrictCard card = game.getDistrictDeck().draw();
                if (card != null) {
                    player.addCardToHand(card);
                    cardsDrawn++;
                }
            }

            // Output result
            if (cardsDrawn > 0) {
                System.out.println("Player " + player.getId() + " used Smithy to draw " + cardsDrawn + " cards.");
            } else {
                System.out.println("Player " + player.getId() + " used Smithy but the district deck is empty.");
            }
            return true;
        }
    }

    /**
     * Observatory ability: when drawing cards, draw 3, keep 1, and place 2 on the bottom of the deck.
     * Triggered when choosing cards instead of taking gold.
     */
    public static class ObservatoryAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have an Observatory district, which allows you to draw 3 cards, keep 1, and return 2 to the bottom when choosing cards.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            // No action needed, handled in HumanPlayer.drawAndChooseCard
            return false;
        }
    }

    /**
     * Haunted City ability. Counts as a chosen color for scoring.
     * Cannot be used if built in the last round.
     */
    public static class HauntedCityAbility implements DistrictAbility {
        private Color chosenColor;

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Haunted City district, which counts as a color of your choice for victory points (not if built in the last round).");
                System.out.println("Use the 'action' command to choose a color.");
                System.out.println("Example: 'action haunted red' to choose red.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            // Ensure correct action name and parameter type
            if (!action.equals("haunted") || params.length != 1 || !(params[0] instanceof String)) {
                return false;
            }

            String colorStr = ((String) params[0]).toLowerCase();
            switch (colorStr) {
                case "red":
                    chosenColor = Color.RED;
                    break;
                case "yellow":
                    chosenColor = Color.YELLOW;
                    break;
                case "green":
                    chosenColor = Color.GREEN;
                    break;
                case "blue":
                    chosenColor = Color.BLUE;
                    break;
                default:
                    System.out.println("Invalid color. Choose red, yellow, green, or blue (e.g., 'action haunted red').");
                    return false;
            }

            System.out.println("Player " + player.getId() + " chose " + chosenColor + " for Haunted City.");
            return true;
        }

        /**
         * Returns the color selected for Haunted City.
         */
        public Color getChosenColor() {
            return chosenColor;
        }
    }

    /**
     * Ability for the Keep district
     *
     * Prevents the district from being destroyed by the Warlord.
     */
    public static class KeepAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            // Show ability information to human players
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Keep district, which cannot be destroyed by the Warlord.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // This is a passive ability; no action is required.
        }
    }

    /**
     * Ability for the Graveyard district (Color: Purple).
     *
     * Allows the player to pay 1 gold to retrieve a district
     * destroyed by the Warlord and place it into their hand.
     */
    public static class GraveyardAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Graveyard district, which allows you to pay 1 gold to take a district destroyed by the Warlord into your hand.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            // Invalid parameters
            if (!action.equals("graveyard") || params.length != 1 || !(params[0] instanceof DistrictCard)) {
                return false;
            }

            // Check if the player has enough gold to use the Graveyard
            DistrictCard destroyed = (DistrictCard) params[0];
            if (player.getGold() < 1) {
                System.out.println("Cannot use Graveyard: You need 1 gold, but you have " + player.getGold() + ".");
                return false;
            }

            // Pay 1 gold and retrieve the destroyed district card
            player.addGold(-1);
            player.addCardToHand(destroyed);
            System.out.println("Player " + player.getId() + " used Graveyard to take " + destroyed.getName() + " into their hand.");
            return true;
        }
    }

    /**
     * Library ability. When drawing cards instead of taking gold,
     * the player keeps both cards instead of choosing one.
     */
    public static class LibraryAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Library district, which allows you to keep both cards when choosing to draw cards.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed, handled in HumanPlayer.drawAndChooseCard
        }
    }

    /**
     * Great Wall ability. Increases the cost for the Warlord to destroy
     * any of the player's other districts by 1 gold.
     */
    public static class GreatWallAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Great Wall district, which increases the cost for the Warlord to destroy your other districts by 1 gold.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * School of Magic ability. Treated as a color of your choice for income.
     */
    public static class SchoolOfMagicAbility implements DistrictAbility {
        private Color chosenColor;

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            // Handled by income collection in Player
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            if (!action.equals("magic") || params.length != 1 || !(params[0] instanceof String)) {
                return false;
            }

            String colorStr = ((String) params[0]).toLowerCase();
            switch (colorStr) {
                case "red":
                    chosenColor = Color.RED;
                    break;
                case "yellow":
                    chosenColor = Color.YELLOW;
                    break;
                case "green":
                    chosenColor = Color.GREEN;
                    break;
                case "blue":
                    chosenColor = Color.BLUE;
                    break;
                default:
                    return false;
            }

            System.out.println("Player " + player.getId() + "'s School of Magic counts as " + chosenColor + " for income this turn.");
            return true;
        }
    }

    /**
     * Lighthouse ability. Lets the player look through the district deck
     * and pick one card to add to their hand.
     *
     * The deck is shuffled after the card is taken.
     */
    public static class LighthouseAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Lighthouse district, which allows you to look through the District Deck and choose one card to add to your hand.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action lighthouse 3' to choose the third card in the deck.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            if (!action.equals("lighthouse") || params.length != 1 || !(params[0] instanceof Integer)) {
                return false;
            }

            int index = (Integer) params[0];
            List<DistrictCard> deckCards = game.getDistrictDeck().getCards();
            if (deckCards.isEmpty()) {
                System.out.println("Cannot use Lighthouse: The district deck is empty.");
                return false;
            }

            if (index < 1 || index > deckCards.size()) {
                System.out.println("Invalid card index. Choose a number between 1 and " + deckCards.size() + ".");
                return false;
            }

            DistrictCard chosen = deckCards.get(index - 1);
            deckCards.remove(chosen);
            player.addCardToHand(chosen);
            Collections.shuffle(deckCards);
            System.out.println("Player " + player.getId() + " used Lighthouse to add " + chosen.getName() + " to their hand.");
            return true;
        }
    }

    /**
     * Armory district ability.
     *
     * Allows the player to destroy their own Armory during their turn
     * to destroy any district in another player's city.
     */
    public static class ArmoryAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have an Armory district, which allows you to destroy it to destroy any other player's district.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action armory 2 1' to destroy Player 2's first district.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            if (!action.equals("armory") || params.length != 2 || !(params[0] instanceof Integer) || !(params[1] instanceof Integer)) {
                return false;
            }

            int targetId = (Integer) params[0];
            int districtIndex = (Integer) params[1] - 1;

            Player target = game.getPlayers().stream()
                    .filter(p -> p.getId() == targetId)
                    .findFirst()
                    .orElse(null);

            if (target == null || target == player) {
                System.out.println("Invalid target player.");
                return false;
            }

            if (districtIndex < 0 || districtIndex >= target.getCity().size()) {
                System.out.println("Invalid district index. Choose a number between 1 and " + target.getCity().size() + ".");
                return false;
            }

            if (target.getCity().size() >= 8) {
                System.out.println("Cannot destroy: Player " + targetId + "'s city is complete.");
                return false;
            }

            DistrictCard toDestroy = target.getCity().get(districtIndex);
            if (toDestroy.getName().equals("Keep")) {
                System.out.println("Cannot destroy: The Keep is protected from destruction.");
                return false;
            }

            // Remove Armory and target district
            player.getCity().remove(district);
            target.getCity().remove(toDestroy);
            System.out.println("Player " + player.getId() + " destroyed their Armory to destroy " + toDestroy.getName() + " from Player " + targetId + ".");

            for (Player p : game.getPlayers()) {
                // Trigger Graveyard ability if available
                if (p != player && p.getCity().stream().anyMatch(d -> d.getName().equals("Graveyard"))) {
                    if (p instanceof citadels.model.HumanPlayer) {
                        System.out.println("Player " + p.getId() + ", you can use Graveyard to take " + toDestroy.getName() + " for 1 gold. Use: action graveyard");
                    } else if (p.getGold() >= 1) {
                        p.getCity().stream()
                                .filter(d -> d.getName().equals("Graveyard"))
                                .findFirst()
                                .ifPresent(d -> d.getAbility().performAction(p, game, d, "graveyard", toDestroy));
                    }
                }
            }

            return true;
        }
    }

    /**
     * Poor House district ability.
     *
     * At the beginning of the player's turn, if they have 0 gold,
     * they receive 1 gold automatically. No manual action is required.
     */
    public static class PoorHouseAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            // No action needed at execute time
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            if (player.getGold() == 0) {
                player.addGold(1);
                System.out.println("Player " + player.getId() + " received 1 gold from Poor House for having no gold.");
            }
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * Bell Tower district ability.
     *
     * Allows the player to announce that the game will end after the round
     * in which any player places their 7th district. This may be triggered
     * even if the Bell Tower itself is the 7th district. If destroyed,
     * the game end condition reverts to normal (8 districts).
     */
    public static class BellTowerAbility implements DistrictAbility {
        private boolean endAtSeven = false;

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Bell Tower district, which allows you to announce that the game ends after the round when a player builds their 7th district.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action belltower' to announce early end.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            if (!action.equals("belltower") || params.length != 0) {
                return false;
            }

            endAtSeven = true;
            System.out.println("Player " + player.getId() + " used Bell Tower to announce the game will end after a player builds their 7th district.");
            return true;
        }

        /**
         * Returns whether the player has activated the early-end condition.
         * If the Bell Tower is destroyed, this flag should be reset externally.
         */
        public boolean isEndAtSeven() {
            return endAtSeven;
        }
    }

    /**
     * Factory district ability.
     *
     * Reduces the cost of building other purple (unique) districts by 1 gold.
     */
    public static class FactoryAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Factory district, which reduces the cost of building other purple districts by 1 gold.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed, handled in Player.buildDistrict
        }
    }

    /**
     * Implements the ability of the Park district card in the Citadels game.
     * The Park district allows a player to draw 2 cards at the end of their turn if their hand is empty.
     * This ability is triggered automatically in Game.handleParkAbility and does not contribute to the player's score.
     */
    public static class ParkAbility implements DistrictAbility {

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Park district, which allows you to draw 2 cards at the end of your turn if your hand is empty.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0; // Park does not provide a score bonus
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * Hospital district ability.
     *
     * If the player is assassinated, they may still take an action
     * (but cannot build or use their character’s power).
     * This effect is handled during the turn flow.
     */
    public static class HospitalAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Hospital district, which allows you to take an action even if assassinated (but not build or use character powers).");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed, handled in Game.handleHospitalTurn
        }
    }

    /**
     * Throne Room district ability.
     *
     * Grants the player 1 gold each time the crown changes hands.
     * Effect is triggered automatically in Game.setCrownedPlayer.
     */
    public static class ThroneRoomAbility implements DistrictAbility {
        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Throne Room district, which gives you 1 gold each time the crown changes players.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed, handled in Game.setCrownedPlayer
        }
    }

    /**
     * Implements the ability of the Dragon Gate district card in the Citadels game.
     * The Dragon Gate district provides a bonus of 2 points to the player's score at the end of the game.
     */
    public static class DragonGateAbility implements DistrictAbility {

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Dragon Gate district, which provides 2 bonus points to your score at the end of the game.");
            }
        }


        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            System.out.println("Player " + player.getId() + " received 2 points from Dragon Gate.");
            return 2;
        }


        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * Implements the ability of the University district card in the Citadels game.
     * The University district provides a bonus of 2 points to the player's score at the end of the game.
     */
    public static class UniversityAbility implements DistrictAbility {

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a University district, which provides 2 bonus points to your score at the end of the game.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            System.out.println("Player " + player.getId() + " received 2 points from University.");
            return 2;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * Implements the ability of the Imperial Treasury district card in the Citadels game.
     * The Imperial Treasury district provides 1 point for each gold in the player's possession at the end of the game.
     */
    public static class ImperialTreasuryAbility implements DistrictAbility {

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have an Imperial Treasury district, which provides 1 point for each gold in your possession at the end of the game.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            int bonus = player.getGold();
            if (bonus > 0) {
                System.out.println("Player " + player.getId() + " received " + bonus + " points from Imperial Treasury for having " + bonus + " gold.");
            }
            return bonus;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * Implements the ability of the Map Room district card in the Citadels game.
     * The Map Room district provides 1 point for each card in the player's hand at the end of the game.
     */
    public static class MapRoomAbility implements DistrictAbility {

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Map Room district, which provides 1 point for each card in your hand at the end of the game.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            int bonus = player.getHand().size();
            if (bonus > 0) {
                System.out.println("Player " + player.getId() + " received " + bonus + " points from Map Room for having " + bonus + " cards in hand.");
            }
            return bonus;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * Implements the ability of the Wishing Well district card in the Citadels game.
     * The Wishing Well district provides 1 point for each other purple district in the player's city at the end of the game.
     */
    public static class WishingWellAbility implements DistrictAbility {

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Wishing Well district, which provides 1 point for each other purple district in your city at the end of the game.");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            int purpleDistrictCount = (int) player.getCity().stream()
                    .filter(d -> d.getColor() == Color.PURPLE && !d.getName().equals("Wishing Well"))
                    .count();
            if (purpleDistrictCount > 0) {
                System.out.println("Player " + player.getId() + " received " + purpleDistrictCount + " points from Wishing Well for having " + purpleDistrictCount + " other purple districts.");
            }
            return purpleDistrictCount;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed
        }
    }

    /**
     * Implements the ability of the Quarry district card in the Citadels game.
     * The Quarry district allows the player to build a duplicate district, with a limit of one duplicate at a time.
     */
    public static class QuarryAbility implements DistrictAbility {

        @Override
        public void execute(Player player, Game game, DistrictCard district) {
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("You have a Quarry district, which allows you to build a duplicate district (only one duplicate at a time).");
            }
        }

        @Override
        public int calculateBonus(Player player, Game game, DistrictCard district) {
            return 0;
        }

        @Override
        public boolean performAction(Player player, Game game, DistrictCard district, String action, Object... params) {
            return false; // No action needed, handled in Player.buildDistrict
        }
    }

    /**
     * Creates and returns the corresponding district ability based on the district name.
     *
     * @param districtName the name of the district (case-insensitive)
     * @return the corresponding {@code DistrictAbility} or {@code null} if no match is found
     */
    public static DistrictAbility createAbility(String districtName) {
        switch (districtName.toLowerCase()) {
            case "laboratory": return new LaboratoryAbility();
            case "museum": return new MuseumAbility();
            case "smithy": return new SmithyAbility();
            case "observatory": return new ObservatoryAbility();
            case "haunted city": return new HauntedCityAbility();
            case "keep": return new KeepAbility();
            case "graveyard": return new GraveyardAbility();
            case "library": return new LibraryAbility();
            case "great wall": return new GreatWallAbility();
            case "school of magic": return new SchoolOfMagicAbility();
            case "lighthouse": return new LighthouseAbility();
            case "armory": return new ArmoryAbility();
            case "poor house": return new PoorHouseAbility();
            case "bell tower": return new BellTowerAbility();
            case "factory": return new FactoryAbility();
            case "park": return new ParkAbility();
            case "hospital": return new HospitalAbility();
            case "throne room": return new ThroneRoomAbility();
            case "dragon gate": return new DragonGateAbility();
            case "university": return new UniversityAbility();
            case "imperial treasury": return new ImperialTreasuryAbility();
            case "map room": return new MapRoomAbility();
            case "wishing well": return new WishingWellAbility();
            case "quarry": return new QuarryAbility();
            default: return null;
        }
    }
}