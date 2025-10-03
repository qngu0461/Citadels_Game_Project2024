package citadels.commands;

import citadels.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the LoadCommand class, covering loading game state from a JSON file.
 */
public class LoadCommandTest {
    private Game game;
    private LoadCommand loadCommand;
    private GameState gameState;

    @BeforeEach
    void setUp() {
        game = new Game(new DistrictDeck(), new CharacterDeck(), 123L);
        gameState = new GameState(game);
        loadCommand = new LoadCommand(game);
    }

    @Test
    void testExecuteLoadValid() {
        // Test loading a valid game state
        Player player = new HumanPlayer(1, game);
        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        game.getPlayers().add(player);
        game.setCrownedPlayer(player);

        // Save the game state
        gameState.save("test_load.json");

        // Verify that the file exists before attempting to load
        File file = new File("test_load.json");
        assertTrue(file.exists(), "Save file should exist before loading");

        game.getPlayers().clear();
        String[] parts = {"load", "test_load.json"};
        boolean result = loadCommand.execute(parts);
        assertTrue(result, "Command should return true");

        file.delete(); // Clean up
    }

    @Test
    void testExecuteLoadInvalidFormat() {
        // Test loading with invalid command format
        String[] parts = {"load"};
        boolean result = loadCommand.execute(parts);
        assertTrue(result, "Command should return true");
        assertTrue(game.getPlayers().isEmpty(), "Game should remain empty");
    }

    @Test
    void testExecuteLoadNonExistentFile() {
        // Test loading a non-existent file
        String[] parts = {"load", "non_existent.json"};
        boolean result = loadCommand.execute(parts);
        assertTrue(result, "Command should return true");
        assertTrue(game.getPlayers().isEmpty(), "Game should remain empty");
    }
}