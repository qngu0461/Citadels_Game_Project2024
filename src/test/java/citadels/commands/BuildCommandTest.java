package citadels.commands;

import citadels.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the BuildCommand class, covering building districts with various conditions.
 */
public class BuildCommandTest {
    private Game game;
    private Player player;
    private BuildCommand buildCommand;

    @BeforeEach
    void setUp() {
        game = new Game(new DistrictDeck(), new CharacterDeck(), 123L);
        player = new HumanPlayer(1, game);
        game.getPlayers().add(player);
        buildCommand = new BuildCommand(player, game);
    }

    @Test
    void testExecuteBuildSuccessfully() {
        // Test building a district successfully
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        player.addCardToHand(card);
        player.addGold(5);
        String[] parts = {"build", "1"};
        boolean result = buildCommand.execute(parts);
        assertTrue(result, "Command should return true");
        assertEquals(1, player.getCity().size(), "City should have 1 district");
        assertEquals(0, player.getHand().size(), "Hand should be empty");
        assertEquals(4, player.getGold(), "Gold should decrease by 1");
    }

    @Test
    void testExecuteBuildNotEnoughGold() {
        // Test building a district with insufficient gold
        DistrictCard card = new DistrictCard("Palace", Color.YELLOW, 5, "", null);
        player.addCardToHand(card);
        player.addGold(2);
        String[] parts = {"build", "1"};
        boolean result = buildCommand.execute(parts);
        assertTrue(result, "Command should return true even if building fails");
        assertEquals(0, player.getCity().size(), "City should remain empty");
        assertEquals(1, player.getHand().size(), "Hand should still have the card");
        assertEquals(2, player.getGold(), "Gold should remain unchanged");
    }

    @Test
    void testExecuteBuildInvalidFormat() {
        // Test building with invalid command format
        String[] parts = {"build"};
        boolean result = buildCommand.execute(parts);
        assertTrue(result, "Command should return true even if invalid");
        assertEquals(0, player.getCity().size(), "City should remain empty");
    }

    @Test
    void testExecuteBuildInvalidIndex() {
        // Test building with invalid index
        String[] parts = {"build", "invalid"};
        boolean result = buildCommand.execute(parts);
        assertTrue(result, "Command should return true even if invalid");
        assertEquals(0, player.getCity().size(), "City should remain empty");
    }

    @Test
    void testExecuteBuildDuplicateDistrict() {
        // Test building a duplicate district (should fail unless Quarry is present)
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        player.addCardToHand(card);
        player.addGold(5);
        buildCommand.execute(new String[]{"build", "1"});

        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        boolean result = buildCommand.execute(new String[]{"build", "1"});
        assertTrue(result, "Command should return true even if building fails");
        assertEquals(1, player.getCity().size(), "City should not have duplicate district");

        // Add Quarry and try again
        player.addCardToCity(new DistrictCard("Quarry", Color.PURPLE, 5, "", null));
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        result = buildCommand.execute(new String[]{"build", "1"});
        assertTrue(result, "Command should return true");
        assertEquals(2, player.getCity().size(), "City should have duplicate district with Quarry");
    }
}