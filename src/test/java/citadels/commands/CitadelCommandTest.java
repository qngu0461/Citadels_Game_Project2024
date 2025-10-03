package citadels.commands;

import citadels.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the CitadelCommand class, covering displaying player cities.
 */
public class CitadelCommandTest {
    private Game game;
    private Player player;
    private CitadelCommand citadelCommand;

    @BeforeEach
    void setUp() {
        game = new Game(new DistrictDeck(), new CharacterDeck(), 123L);
        player = new HumanPlayer(1, game);
        game.getPlayers().add(player);
        citadelCommand = new CitadelCommand(player, game);
    }

    @Test
    void testExecuteCitadelOwnCityEmpty() {
        // Test displaying own city when empty
        String[] parts = {"citadel"};
        boolean result = citadelCommand.execute(parts);
        assertTrue(result, "Command should return true");
        assertTrue(player.getCity().isEmpty(), "City should be empty");
    }

    @Test
    void testExecuteCitadelOwnCityWithDistricts() {
        // Test displaying own city with districts
        player.addCardToCity(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        String[] parts = {"citadel"};
        boolean result = citadelCommand.execute(parts);
        assertTrue(result, "Command should return true");
        assertEquals(1, player.getCity().size(), "City should have 1 district");
    }

    @Test
    void testExecuteCitadelOtherPlayerCity() {
        // Test displaying another player's city
        Player otherPlayer = new AIPlayer(2, game, new java.util.Random(123L));
        otherPlayer.addCardToCity(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        game.getPlayers().add(otherPlayer);
        String[] parts = {"citadel", "2"};
        boolean result = citadelCommand.execute(parts);
        assertTrue(result, "Command should return true");
        assertEquals(1, otherPlayer.getCity().size(), "Other player's city should have 1 district");
    }

    @Test
    void testExecuteCitadelInvalidPlayerId() {
        // Test displaying city with invalid player ID
        String[] parts = {"citadel", "3"};
        boolean result = citadelCommand.execute(parts);
        assertTrue(result, "Command should return true");
    }

    @Test
    void testExecuteCitadelInvalidFormat() {
        // Test displaying city with invalid format
        String[] parts = {"citadel", "1", "extra"};
        boolean result = citadelCommand.execute(parts);
        assertTrue(result, "Command should return true");
    }
}