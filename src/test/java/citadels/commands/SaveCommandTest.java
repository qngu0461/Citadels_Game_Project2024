package citadels.commands;

import citadels.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the SaveCommand class, covering saving game state to a JSON file.
 */
public class SaveCommandTest {
    private Game game;
    private SaveCommand saveCommand;

    @BeforeEach
    void setUp() {
        game = new Game(new DistrictDeck(), new CharacterDeck(), 123L);
        saveCommand = new SaveCommand(game);
    }

    @Test
    void testExecuteSaveWithFilename() {
        // Test saving with a specified filename
        Player player = new HumanPlayer(1, game);
        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        game.getPlayers().add(player);
        game.setCrownedPlayer(player);

        String[] parts = {"save", "test_save.json"};
        boolean result = saveCommand.execute(parts);
        assertTrue(result, "Command should return true");

        File file = new File("test_save.json");
        assertTrue(file.exists(), "Save file should exist");
        file.delete(); // Clean up
    }

    @Test
    void testExecuteSaveDefaultFilename() {
        // Test saving with default filename
        Player player = new HumanPlayer(1, game);
        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        game.getPlayers().add(player);
        game.setCrownedPlayer(player);

        String[] parts = {"save"};
        boolean result = saveCommand.execute(parts);
        assertTrue(result, "Command should return true");

        File file = new File("last_game.json");
        assertTrue(file.exists(), "Default save file should exist");
        file.delete(); // Clean up
    }
}