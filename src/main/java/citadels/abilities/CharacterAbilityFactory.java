package citadels.abilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.Collections;

import citadels.model.Game;
import citadels.model.Player;
import citadels.model.CharacterType;
import citadels.model.DistrictCard;
import citadels.model.CharacterCard;
import citadels.model.Color;

/**
 * Factory for creating character abilities based on character type.
 */
public class CharacterAbilityFactory {

    /**
     * A default no-op ability used when no specific ability is defined.
     */
    public static class DefaultAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            // No special action
        }
    }

    /**
     * Creates a character ability based on the given {@link CharacterType}.
     *
     * @param type the character type
     * @return the corresponding character ability
     */
    public static CharacterAbility createAbility(CharacterType type) {
        switch (type) {
            case ASSASSIN: return new AssassinAbility();
            case THIEF: return new ThiefAbility();
            case MAGICIAN: return new MagicianAbility();
            case KING: return new KingAbility();
            case BISHOP: return new BishopAbility();
            case MERCHANT: return new MerchantAbility();
            case ARCHITECT: return new ArchitectAbility();
            case WARLORD: return new WarlordAbility();
            default: return new DefaultAbility();
        }
    }

    /**
     * Assassin character ability: Selects a character to assassinate.
     */
    public static class AssassinAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            List<CharacterCard> availableCharacters = game.getCharacterDeck().getCards();
            if (availableCharacters.isEmpty()) {
                System.out.println("No characters available to kill.");
                return;
            }

            CharacterType targetType = null;

            // Prompt human players to select a character to assassinate
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("Who do you want to kill? Choose a character from 2-8:");
                while (true) {
                    System.out.print("> ");
                    String input = new java.util.Scanner(System.in).nextLine();
                    try {
                        int rank = Integer.parseInt(input);
                        if (rank >= 2 && rank <= 8) {
                            targetType = CharacterType.values()[rank - 1];
                            System.out.println("You chose to kill the " + targetType.getName());
                            break;
                        }
                        System.out.println("Invalid input. Please enter a number between 2 and 8.");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please enter a number between 2 and 8.");
                    }
                }
            } else {
                for (CharacterCard card : availableCharacters) {
                    // AI prioritizes killing King or Architect, otherwise picks randomly
                    if (card.getType() == CharacterType.KING || card.getType() == CharacterType.ARCHITECT) {
                        targetType = card.getType();
                        break;
                    }
                }
                if (targetType == null) {
                    targetType = availableCharacters.get(new Random().nextInt(availableCharacters.size())).getType();
                }
                System.out.println("Player " + player.getId() + " chose to kill the " + targetType.getName() + ".");
            }

            // Apply assassination
            for (Player p : game.getPlayers()) {
                if (p.getCharacter() != null && p.getCharacter().getType() == targetType) {
                    p.setAssassinated(true);
                    return;
                }
            }
            System.out.println("No one chose the " + targetType.getName() + ", so no one was killed.");
        }
    }

    /**
     * Thief character ability: Selects a character to steal gold from.
     */
    public static class ThiefAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            List<CharacterCard> availableCharacters = game.getCharacterDeck().getCards();
            List<CharacterType> validTargets = new ArrayList<>();

            // Only characters from rank 3–8 are valid targets (Assassin excluded)
            for (CharacterCard card : availableCharacters) {
                if (card.getRank() >= 3 && card.getRank() <= 8) {
                    validTargets.add(card.getType());
                }
            }
            if (validTargets.isEmpty()) {
                System.out.println("No characters available to steal from.");
                return;
            }

            CharacterType targetType = null;

            // Human player input
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("Who do you want to steal from? Choose a character from 3-8:");
                while (true) {
                    System.out.print("> ");
                    String input = new java.util.Scanner(System.in).nextLine();
                    try {
                        int rank = Integer.parseInt(input);
                        if (rank >= 3 && rank <= 8) {
                            targetType = CharacterType.values()[rank - 1];
                            boolean isTargetAssassinated = false;
                            for (Player p : game.getPlayers()) {
                                if (p.getCharacter() != null && p.getCharacter().getType() == targetType && p.isAssassinated()) {
                                    isTargetAssassinated = true;
                                    break;
                                }
                            }
                            if (isTargetAssassinated) {
                                System.out.println("Cannot steal from " + targetType.getName() + ": They have been assassinated.");
                                continue;
                            }
                            System.out.println("Player " + player.getId() + " chose to steal from the " + targetType.getName());
                            break;
                        }
                        System.out.println("Invalid input. Please enter a number between 3 and 8.");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Please enter a number between 3 and 8.");
                    }
                }
            } else {
                // AI prioritizes a non-assassinated character with gold
                for (Player p : game.getPlayers()) {
                    if (p != player && p.getCharacter() != null && p.getCharacter().getRank() >= 3
                            && p.getCharacter().getRank() <= 8 && p.getGold() > 0 && !p.isAssassinated()) {
                        targetType = p.getCharacter().getType();
                        break;
                    }
                }
                // If no preferred target, pick randomly from safe targets
                if (targetType == null) {
                    List<CharacterType> nonAssassinatedTargets = new ArrayList<>();
                    for (CharacterType type : validTargets) {
                        boolean isAssassinated = false;
                        for (Player p : game.getPlayers()) {
                            if (p.getCharacter() != null && p.getCharacter().getType() == type && p.isAssassinated()) {
                                isAssassinated = true;
                                break;
                            }
                        }
                        if (!isAssassinated) {
                            nonAssassinatedTargets.add(type);
                        }
                    }
                    if (nonAssassinatedTargets.isEmpty()) {
                        System.out.println("No characters available to steal from (all potential targets have been assassinated).");
                        return;
                    }
                    targetType = nonAssassinatedTargets.get(new Random().nextInt(nonAssassinatedTargets.size()));
                }
                System.out.println("Player " + player.getId() + " chose to steal from the " + targetType.getName() + ".");
            }
            // Mark the stolen character
            ((citadels.model.CharacterDeck) game.getCharacterDeck()).setStolenCharacter(new CharacterCard(targetType, createAbility(targetType)));
        }
    }

    /**
     * Magician character ability.
     *
     * Lets the player either:
     * - Swap hands with another player
     * - Discard up to two cards and redraw the same number
     */
    public static class MagicianAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            // Human players receive instructions through the console.
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("As the Magician, you can either swap hands with another player or discard and redraw cards.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action swap 2' to swap hands with Player 2, or 'action redraw 1,2' to discard and redraw cards at positions 1 and 2.");

            } else if (!player.isAssassinated()) {
                // Prevent AI from repeating a special action
                if (player.hasPerformedSpecialAction()) {
                    if (game.isDebugMode()) {
                        System.out.println("DEBUG: AI Player " + player.getId() + " has already performed a special action this turn.");
                    }
                    return;
                }

                if (game.isDebugMode()) {
                    System.out.println("DEBUG: AI Player " + player.getId() + " executing Magician ability");
                    System.out.println("DEBUG: Before swap - Player " + player.getId() + " hand: " + player.getHand().stream()
                            .map(DistrictCard::getName).collect(Collectors.joining(", ")));
                }

                Player target = null;
                int maxCards = 0;
                for (Player p : game.getPlayers()) {
                    if (p != player && !p.isAssassinated() && p.getHand().size() > maxCards) {
                        maxCards = p.getHand().size();
                        target = p; // Player with maximum of district cards
                    }
                }
                boolean actionPerformed = false;

                // AI chooses to swap if the target has more cards
                if (target != null && target.getHand().size() > player.getHand().size()) {
                    if (player.getHand().isEmpty() && target.getHand().isEmpty()) {
                        System.out.println("Player " + player.getId() + " and Player " + target.getId() + " both have empty hands. No swap performed.");
                    } else {
                        if (player.getHand().isEmpty()) {
                            System.out.println("Player " + player.getId() + " has an empty hand, but received " + target.getHand().size() + " cards from Player " + target.getId() + ".");
                        } else if (target.getHand().isEmpty()) {
                            System.out.println("Player " + target.getId() + " has an empty hand, but received " + player.getHand().size() + " cards from Player " + player.getId() + ".");
                        }
                        List<DistrictCard> playerHand = new ArrayList<>(player.getHand());
                        List<DistrictCard> targetHand = new ArrayList<>(target.getHand());
                        player.clearHand();
                        target.clearHand();
                        player.addCardsToHand(targetHand);
                        target.addCardsToHand(playerHand);
                        if (!player.getHand().isEmpty() && !targetHand.isEmpty()) {
                            System.out.println("Player " + player.getId() + " swapped hands with Player " + target.getId() + ".");
                        }
                        System.out.println("Player " + player.getId() + "'s hand after swap: " + (player.getHand().isEmpty() ? "empty" :
                                player.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                        System.out.println("Player " + target.getId() + "'s hand after swap: " + (target.getHand().isEmpty() ? "empty" :
                                target.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                        if (game.isDebugMode()) {
                            System.out.println("DEBUG: After swap - Player " + player.getId() + " hand: " + (player.getHand().isEmpty() ? "empty" :
                                    player.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                            System.out.println("DEBUG: After swap - Player " + target.getId() + " hand: " + (target.getHand().isEmpty() ? "empty" :
                                    target.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                        }
                        // Mark as performed only if swap was successful
                        actionPerformed = true;
                    }
                } else {
                    // AI fallback: discard and redraw (target's number of card is smaller than player's number of card)
                    if (target == null) {
                        System.out.println("Player " + player.getId() + " could not find a valid target to swap hands with.");
                    } else {
                        System.out.println("Player " + player.getId() + "'s hand (" + player.getHand().size() + " cards) is not smaller than Player " +
                                target.getId() + "'s hand (" + target.getHand().size() + " cards). Switching to redraw.");
                    }
                    if (player.getHand().isEmpty()) {
                        System.out.println("Player " + player.getId() + " has no cards to discard for redraw.");
                    } else {
                        DistrictCard testDraw = game.getDistrictDeck().draw();
                        if (testDraw == null) {
                            System.out.println("Player " + player.getId() + " cannot redraw: District deck is empty.");
                        } else {
                            game.getDistrictDeck().returnToBottom(testDraw);

                            // card index to discard
                            List<Integer> toDiscard = new ArrayList<>();
                            for (int i = 0; i < Math.min(player.getHand().size(), 2); i++) {
                                toDiscard.add(i);
                            }
                            List<DistrictCard> discardedCards = new ArrayList<>();
                            Collections.sort(toDiscard, Collections.reverseOrder());
                            for (int index : toDiscard) {
                                DistrictCard card = player.getHand().get(index);
                                discardedCards.add(card);
                            }

                            List<DistrictCard> currentHand = new ArrayList<>(player.getHand());
                            for (DistrictCard card : discardedCards) {
                                currentHand.remove(card);
                            }
                            player.clearHand();
                            player.addCardsToHand(currentHand);

                            List<DistrictCard> newCards = new ArrayList<>();
                            for (int i = 0; i < discardedCards.size(); i++) {
                                DistrictCard card = game.getDistrictDeck().draw();
                                if (card == null) {
                                    for (DistrictCard tempCard : newCards) {
                                        game.getDistrictDeck().returnToBottom(tempCard);
                                    }
                                    player.addCardsToHand(discardedCards);
                                    System.out.println("Player " + player.getId() + " cannot redraw: Not enough cards in deck.");
                                    break;
                                }
                                newCards.add(card);
                            }
                            // Proceed only if all redraw cards were successfully drawn
                            if (newCards.size() == discardedCards.size()) {
                                for (DistrictCard card : discardedCards) {
                                    game.getDistrictDeck().returnToBottom(card);
                                }
                                int cardsDrawn = 0;
                                for (DistrictCard card : newCards) {
                                    player.addCardToHand(card);
                                    cardsDrawn++;
                                }
                                System.out.println("Player " + player.getId() + " discarded: " + discardedCards.stream()
                                        .map(DistrictCard::getName).collect(Collectors.joining(", ")));
                                System.out.println("Player " + player.getId() + " drew: " + newCards.stream()
                                        .map(DistrictCard::getName).collect(Collectors.joining(", ")));
                                System.out.println("Player " + player.getId() + " redrew " + cardsDrawn + " cards.");
                                if (game.isDebugMode()) {
                                    System.out.println("DEBUG: After redraw - Player " + player.getId() + " hand: " + (player.getHand().isEmpty() ? "empty" :
                                            player.getHand().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                                }
                                // Redraw successfully
                                actionPerformed = true;
                            }
                        }
                    }
                }
                // Mark that the special action was performed only if it succeeded
                if (actionPerformed) {
                    player.setPerformedSpecialAction(true);
                }
            }
        }
    }

    /**
     * King ability: gains 1 gold per yellow district and receives the crown
     * to choose characters first in the next round.
     */
    public static class KingAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            // Count yellow districts in the player's city
            int goldFromDistricts = (int) player.getCity().stream()
                    .filter(d -> d.getColor() == Color.YELLOW)
                    .count();

            // Collect gold if any yellow districts are present
            if (goldFromDistricts > 0) {
                player.addGold(goldFromDistricts);
                System.out.println("Player " + player.getId() + " collected " + goldFromDistricts + " gold from yellow districts as the King.");
            } else {
                System.out.println("Player " + player.getId() + " has no yellow districts to collect gold from as the King.");
            }

            // Grant the crown to this player
            game.setCrownedPlayer(player);
            System.out.println("Player " + player.getId() + " received the crown as the King and will choose characters first in the next round.");
        }
    }

    /**
     * Bishop ability: Gains 1 gold for each blue district.
     * Protects the player's city from the Warlord unless the Bishop is assassinated.
     */
    public static class BishopAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            int goldFromDistricts = (int) player.getCity().stream()
                    .filter(d -> d.getColor() == Color.BLUE)
                    .count();

            // Count the number of blue (religious) districts
            if (goldFromDistricts > 0) {
                player.addGold(goldFromDistricts);
                System.out.println("Player " + player.getId() + " collected " + goldFromDistricts + " gold from blue districts as the Bishop.");
            } else {
                System.out.println("Player " + player.getId() + " has no blue districts to collect gold from as the Bishop.");
            }

            // Notify protection status
            if (!player.isAssassinated()) {
                System.out.println("Player " + player.getId() + "'s districts are protected from the Warlord as the Bishop.");
            } else {
                System.out.println("Player " + player.getId() + " is the Bishop but has been assassinated, so their districts are not protected.");
            }
        }
    }

    /**
     * Merchant ability: Gains 1 gold for each green district
     * and receives 1 additional gold as a bonus.
     */
    public static class MerchantAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            // Count the number of green (trade) districts
            int goldFromDistricts = (int) player.getCity().stream()
                    .filter(d -> d.getColor() == Color.GREEN)
                    .count();

            // Add gold based on green districts
            if (goldFromDistricts > 0) {
                player.addGold(goldFromDistricts);
                System.out.println("Player " + player.getId() + " collected " + goldFromDistricts + " gold from green districts as the Merchant.");
            } else {
                System.out.println("Player " + player.getId() + " has no green districts to collect gold from as the Merchant.");
            }

            // Add the Merchant's bonus gold
            player.addGold(1);
            System.out.println("Player " + player.getId() + " collected 1 gold from merchant action.");
        }
    }

    /**
     * Architect ability: Allows the player to build up to 3 districts
     * this turn and draw 2 additional district cards.
     */
    public static class ArchitectAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            // Increase the build limit to 3 for this turn
            player.setBuildLimit(3);

            // Draw 2 district cards
            int cardsDrawn = 0;
            for (int i = 0; i < 2; i++) {
                DistrictCard card = game.getDistrictDeck().draw();
                if (card != null) {
                    player.addCardToHand(card);
                    cardsDrawn++;
                }
            }
            System.out.println("Player " + player.getId() + " drew " + cardsDrawn + " cards for architect action");
        }
    }

    /**
     * Warlord character ability.
     *
     * Grants gold for each red (military) district the player owns and allows them to destroy
     * a district from another player's city at a reduced cost (1 less gold).
     */
    public static class WarlordAbility implements CharacterAbility {
        @Override
        public void execute(Player player, Game game, CharacterCard character) {
            // Gain gold for each red district
            int goldFromDistricts = (int) player.getCity().stream()
                    .filter(d -> d.getColor() == Color.RED)
                    .count();
            if (goldFromDistricts > 0) {
                player.addGold(goldFromDistricts);
                System.out.println("Player " + player.getId() + " collected " + goldFromDistricts + " gold from red districts as the Warlord.");
            } else {
                System.out.println("Player " + player.getId() + " has no red districts to collect gold from as the Warlord.");
            }

            // Human players must trigger destroy via action command
            if (player instanceof citadels.model.HumanPlayer) {
                System.out.println("As the Warlord, you can destroy a district by paying 1 less gold than its cost.");
                System.out.println("Use the 'action' command to perform this ability.");
                System.out.println("Example: 'action destroy 2 1' to destroy the first district of Player 2 (cannot destroy if they are the Bishop and not assassinated).");
            } else if (!player.isAssassinated()) {
                if (player.hasPerformedSpecialAction()) {
                    if (game.isDebugMode()) {
                        System.out.println("DEBUG: AI Player " + player.getId() + " has already performed a special action this turn (destroy).");
                    }
                    return;
                }

                if (game.isDebugMode()) {
                    System.out.println("DEBUG: AI Player " + player.getId() + " executing Warlord ability");
                }

                Player target = null;
                DistrictCard toDestroy = null;
                int minCost = Integer.MAX_VALUE;

                // Look for destroyable districts in opponents' cities
                for (Player p : game.getPlayers()) {
                    if (p != player && p.getCity().size() < 8) {
                        boolean isProtectedByBishop = p.getCharacter() != null
                                && p.getCharacter().getType() == CharacterType.BISHOP
                                && !p.isAssassinated();
                        if (isProtectedByBishop) {
                            continue;
                        }
                        for (DistrictCard d : p.getCity()) {
                            if (!d.getName().equals("Keep")) {
                                int cost = d.getCost() - 1;

                                // Great Wall adds 1 to the cost unless targeting itself
                                if (p.getCity().stream().anyMatch(c -> c.getName().equals("Great Wall")) && !d.getName().equals("Great Wall")) {
                                    cost++;
                                }
                                cost = Math.max(0, cost);
                                if (cost < minCost && player.getGold() >= cost) {
                                    minCost = cost;
                                    target = p;
                                    toDestroy = d;
                                }
                            }
                        }
                    }
                }
                if (target != null && toDestroy != null) {
                    player.addGold(-minCost);
                    boolean destroyed = false;

                    // Revalidate conditions before destroying
                    if (toDestroy.getName().equals("Keep")) {
                        if (game.isDebugMode()) {
                            System.out.println("DEBUG: Cannot destroy Keep.");
                        }
                    } else if (player.getGold() < minCost) {
                        if (game.isDebugMode()) {
                            System.out.println("DEBUG: Not enough gold to destroy " + toDestroy.getName() + ".");
                        }
                    } else if (target.getCity().size() >= 8) {
                        if (game.isDebugMode()) {
                            System.out.println("DEBUG: Cannot destroy: Player " + target.getId() + "'s city is complete.");
                        }
                    } else if (target.getCharacter() != null && target.getCharacter().getType() == CharacterType.BISHOP && !target.isAssassinated()) {
                        if (game.isDebugMode()) {
                            System.out.println("DEBUG: Player " + target.getId() + " is protected as Bishop.");
                        }
                    } else {
                        final DistrictCard finalToDestroy = toDestroy;
                        target.removeDistrictFromCity(finalToDestroy);
                        System.out.println("Player " + player.getId() + " destroyed " + finalToDestroy.getName() + " from Player " + target.getId() + " for " + minCost + " gold.");
                        System.out.println("Player " + target.getId() + "'s city after destroy: " + (target.getCity().isEmpty() ? "empty" :
                                target.getCity().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                        if (game.isDebugMode()) {
                            System.out.println("DEBUG: Target city after destroy: " + (target.getCity().isEmpty() ? "empty" :
                                    target.getCity().stream().map(DistrictCard::getName).collect(Collectors.joining(", "))));
                        }

                        // Check for Graveyard effect in other players' cities
                        for (Player p : game.getPlayers()) {
                            if (p != player && p.getCity().stream().anyMatch(d -> d.getName().equals("Graveyard")) && p.getGold() >= 1) {
                                Optional<DistrictCard> graveyardCard = p.getCity().stream()
                                        .filter(d -> d.getName().equals("Graveyard"))
                                        .findFirst();
                                graveyardCard.ifPresent(d -> d.getAbility().performAction(p, game, d, "graveyard", finalToDestroy));
                            }
                        }
                        destroyed = true;
                    }

                    // Mark special action if destruction was successful
                    if (destroyed) {
                        player.setPerformedSpecialAction(true);
                    } else {
                        player.addGold(minCost); // Refund gold if destruction fails
                    }
                }
            }
        }
    }
}