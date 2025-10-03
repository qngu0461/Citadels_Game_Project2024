package citadels.commands;

import citadels.model.*;
import citadels.abilities.DistrictAbilityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the InfoCommand class, covering displaying card and character information.
 */
public class InfoCommandTest {
    private Game game;
    private Player player;
    private InfoCommand infoCommand;

    @BeforeEach
    void setUp() {
        game = new Game(new DistrictDeck(), new CharacterDeck(), 123L);
        player = new HumanPlayer(1, game);
        infoCommand = new InfoCommand(player, game);
    }

    @Test
    void testExecuteInfoCard() {
        // Test displaying info for a card in hand
        player.addCardToHand(new DistrictCard("Laboratory", Color.PURPLE, 5,
                "Discard 1 card to receive 1 gold.", DistrictAbilityFactory.createAbility("Laboratory")));
        String[] parts = {"info", "1"};
        boolean result = infoCommand.execute(parts);
        assertTrue(result, "Command should return true");
    }

    @Test
    void testExecuteInfoCharacter() {
        // Test displaying info for a character
        String[] parts = {"info", "King"};
        boolean result = infoCommand.execute(parts);
        assertTrue(result, "Command should return true");
    }

    @Test
    void testExecuteInfoInvalidIndex() {
        // Test displaying info with invalid card index
        String[] parts = {"info", "1"};
        boolean result = infoCommand.execute(parts);
        assertTrue(result, "Command should return true");
    }

    @Test
    void testExecuteInfoInvalidFormat() {
        // Test displaying info with invalid format
        String[] parts = {"info"};
        boolean result = infoCommand.execute(parts);
        assertTrue(result, "Command should return true");
    }

    @Test
    void testExecuteInfoInvalidCharacterName() {
        // Test displaying info with invalid character name
        String[] parts = {"info", "InvalidCharacter"};
        boolean result = infoCommand.execute(parts);
        assertTrue(result, "Command should return true");
    }
}