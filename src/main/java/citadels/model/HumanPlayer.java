package citadels.model;

import citadels.commands.CommandHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Represents a human player in the Citadels game.
 */
public class HumanPlayer extends Player {
    private final CommandHandler commandHandler;
    private boolean turnEnded;

    /**
     * Constructs a human player.
     *
     * @param id the player ID
     * @param game the game instance
     */
    public HumanPlayer(int id, Game game) {
        super(id, game);
        this.commandHandler = new CommandHandler(this, game);
        this.turnEnded = false;
    }

    /**
     * Prompts the player to choose a character from a list of available cards.
     *
     * @param available the list of available characters
     * @return the selected character card
     */
    @Override
    public CharacterCard chooseCharacter(List<CharacterCard> available) {
        // Show the character selection message unless continuing from a saved state
        if (!game.getGameState().isChoosingCharacter()) {
            System.out.println("Choose your character. Available characters:");
            System.out.println(available.stream()
                    .map(CharacterCard::getName)
                    .collect(Collectors.joining(", ")));
        }

        // Set the isChoosingCharacter flag before entering the input loop
        game.getGameState().setChoosingCharacter(true);

        while (true) {
            System.out.print("> ");
            String input = new Scanner(System.in).nextLine().toLowerCase();
            for (CharacterCard card : available) {
                if (card.getName().toLowerCase().equals(input)) {
                    available.remove(card);
                    setCharacter(card);
                    // Clear the flag after selection is complete
                    game.getGameState().setChoosingCharacter(false);
                    return card;
                }
            }
            System.out.println("Invalid character. Available characters: " +
                    available.stream().map(CharacterCard::getName).collect(Collectors.joining(", ")));
        }
    }

    /** Executes the player's turn, including resource collection and command input.*/
    @Override
    public void takeTurn() {
        super.takeTurn();
        turnEnded = false;
        promptForResourceChoice();
        processCommands();
    }

    /** Prompts the player to choose between collecting gold or drawing cards.*/
    private void promptForResourceChoice() {
        System.out.println("Collect 2 gold or draw two cards and pick one [gold/cards]:");
        while (true) {
            System.out.print("> ");
            String input = new Scanner(System.in).nextLine().toLowerCase();
            if (input.equals("gold")) {
                addGold(2);
                System.out.println("Player " + id + " received 2 gold.");
                break;
            } else if (input.equals("cards")) {
                drawAndChooseCard();
                break;
            } else {
                System.out.println("Invalid input. Enter 'gold' or 'cards':");
            }
        }
    }

    /** Handles drawing and choosing district cards, considering Library and Observatory effects.*/
    private void drawAndChooseCard() {
        List<DistrictCard> drawnCards = new ArrayList<>();
        boolean hasLibrary = city.stream().anyMatch(d -> d.getName().equals("Library"));
        boolean hasObservatory = city.stream().anyMatch(d -> d.getName().equals("Observatory"));
        int numCardsToDraw = hasObservatory ? 3 : 2;

        // Draw cards from the deck
        for (int i = 0; i < numCardsToDraw; i++) {
            DistrictCard card = game.getDistrictDeck().draw();
            if (card != null) {
                drawnCards.add(card);
            }
        }

        if (drawnCards.isEmpty()) {
            System.out.println("No cards available to draw.");
            return;
        }

        // Prompt player to choose one card
        System.out.println("Player " + id + " chose cards.");
        System.out.println("Pick one of the following cards: 'collect card <option>'.");
        for (int i = 0; i < drawnCards.size(); i++) {
            DistrictCard card = drawnCards.get(i);
            System.out.println((i + 1) + ". " + card.getName() + " [" + card.getColor().toString().toLowerCase() + "], cost: " + card.getCost());
        }

        while (!drawnCards.isEmpty()) {
            System.out.print("> ");
            String input = new Scanner(System.in).nextLine().toLowerCase();
            if (input.startsWith("collect card ")) {
                try {
                    int index = Integer.parseInt(input.substring(12).trim()) - 1;
                    if (index >= 0 && index < drawnCards.size()) {
                        DistrictCard chosenCard = drawnCards.get(index);
                        addCardToHand(chosenCard);
                        System.out.println("You chose card " + chosenCard.getName() + " [" + chosenCard.getColor().toString().toLowerCase() + chosenCard.getCost() + "]");
                        drawnCards.remove(index);

                        // If the player has Library, they keep the rest as well
                        if (hasLibrary) {
                            drawnCards.forEach(this::addCardToHand);
                            drawnCards.clear();
                        }
                        break;
                    } else {
                        System.out.println("Invalid choice.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid choice.");
                }
            } else {
                System.out.println("Invalid choice.");
            }
        }

        // Return any unchosen cards to the bottom of the deck
        for (DistrictCard card : drawnCards) {
            game.getDistrictDeck().returnToBottom(card);
        }
    }

    /**
     * Continuously processes player input commands until the turn ends.
     */
    private void processCommands() {
        while (!turnEnded) {
            System.out.print("> ");
            String input = new Scanner(System.in).nextLine();

            // Optional reminder for the player
            if (input.equals("t")) {
                System.out.println("Your turn");
            }

            // If the command is invalid or signals end of turn, exit the loop
            if (!commandHandler.handleCommand(input)) {
                turnEnded = true;
            }
        }
    }

    /**
     * Returns whether the player's turn has ended.
     *
     * @return true if the turn has ended, false otherwise
     */
    public boolean isTurnEnded() {
        return turnEnded;
    }

    /**
     * Returns the command handler for this human player.
     *
     * @return the command handler
     */
    public CommandHandler getCommandHandler() {
        return commandHandler;
    }
}