package citadels;

import citadels.model.Game;
import citadels.model.DistrictDeck;
import citadels.model.CharacterDeck;
import citadels.model.GameStateDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.Scanner;

public class App {
    private static final String DEFAULT_SAVE_FILE = "last_game.json";

    public static void main(String[] args) {
        long seed = 12345L;
        Game game;
        boolean isLoaded = false;

        File saveFile = new File(DEFAULT_SAVE_FILE);
        if (saveFile.exists()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                GameStateDTO gameStateDTO = mapper.readValue(saveFile, GameStateDTO.class);

                if (gameStateDTO.getCurrentPhase() != Game.GamePhase.GAME_OVER) {
                    System.out.println("A previous game was found that hasn't ended yet.");
                    System.out.println("Would you like to load the previous game or start a new one? [load/new]");
                    Scanner scanner = new Scanner(System.in);
                    while (true) {
                        System.out.print("> ");
                        String input = scanner.nextLine().trim().toLowerCase();
                        if (input.equals("load")) {
                            game = new Game(new DistrictDeck(), new CharacterDeck(), gameStateDTO.getRandomSeed());
                            game.getGameState().load(DEFAULT_SAVE_FILE);
                            System.out.println("Loaded previous game.");
                            isLoaded = true;
                            break;
                        } else if (input.equals("new")) {
                            game = new Game(new DistrictDeck(), new CharacterDeck(), seed);
                            System.out.println("Starting a new game.");
                            break;
                        } else {
                            System.out.println("Invalid input. Please enter 'load' or 'new':");
                        }
                    }
                } else {
                    System.out.println("Previous game has ended. Starting a new game.");
                    game = new Game(new DistrictDeck(), new CharacterDeck(), seed);
                }
            } catch (Exception e) {
                System.out.println("Failed to load previous game state: " + e.getMessage());
                System.out.println("Starting a new game.");
                game = new Game(new DistrictDeck(), new CharacterDeck(), seed);
            }
        } else {
            System.out.println("No previous game found. Starting a new game.");
            game = new Game(new DistrictDeck(), new CharacterDeck(), seed);
        }

        final Game finalGame = game;
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                if (finalGame.getCurrentPhase() != Game.GamePhase.GAME_OVER) {
                    System.out.println("Saving game state before shutdown...");
                    finalGame.getGameState().save(DEFAULT_SAVE_FILE);
                    System.out.println("Game state saved to " + DEFAULT_SAVE_FILE);
                }
            } catch (Exception e) {
                System.err.println("Failed to save game state during shutdown: " + e.getMessage());
            }
        }));

        game.run(isLoaded);

        if (isLoaded && game.getPlayers().isEmpty()) {
            System.out.println("Loaded game state is invalid. Starting a new game.");
            game.initialize();
            game.run(false);
        }
    }
}
