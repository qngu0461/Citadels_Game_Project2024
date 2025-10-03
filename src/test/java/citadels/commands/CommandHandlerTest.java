package citadels.commands;

import citadels.abilities.DistrictAbility;
import citadels.model.*;
import citadels.abilities.CharacterAbilityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for the CommandHandler class, covering all user commands and actions.
 */
public class CommandHandlerTest {
    private Game game;
    private Player player;
    private Player otherPlayer;
    private CommandHandler commandHandler;
    private DistrictDeck districtDeck;
    private CharacterDeck characterDeck;

    @BeforeEach
    void setUp() {
        districtDeck = new DistrictDeck();
        characterDeck = new CharacterDeck();
        game = new Game(districtDeck, characterDeck, 123L);
        player = new HumanPlayer(1, game);
        otherPlayer = new AIPlayer(2, game, new java.util.Random(123L));
        game.getPlayers().add(player);
        game.getPlayers().add(otherPlayer);
        commandHandler = new CommandHandler(player, game);
    }

    @Test
    void testHandleCommandHand() {
        // Test 'hand' command
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        player.addGold(5);
        boolean result = commandHandler.handleCommand("hand");
        assertTrue(result, "Command should return true");
    }

    @Test
    void testHandleCommandGold() {
        // Test 'gold' command
        player.addGold(5);
        boolean result = commandHandler.handleCommand("gold");
        assertTrue(result, "Command should return true");
    }

    @Test
    void testHandleCommandEnd() {
        // Test 'end' command
        boolean result = commandHandler.handleCommand("end");
        assertFalse(result, "Command should return false to end turn");
    }

    @Test
    void testHandleCommandInvalid() {
        // Test invalid command
        boolean result = commandHandler.handleCommand("invalid");
        assertTrue(result, "Command should return true");
    }

    @Test
    void testHandleActionSwap() {
        // Test 'action swap' command for Magician
        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MAGICIAN, CharacterAbilityFactory.createAbility(CharacterType.MAGICIAN)));
        game.setCurrentTurnRank(3); // Magician's rank
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        otherPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));

        boolean result = commandHandler.handleCommand("action swap 2");
        assertTrue(result, "Command should return true");
        assertEquals(1, player.getHand().size(), "Player should have 1 card after swap");
        assertEquals("Temple", player.getHand().get(0).getName(), "Player should have Temple after swap");
        assertEquals(1, otherPlayer.getHand().size(), "Target should have 1 card after swap");
        assertEquals("Tavern", otherPlayer.getHand().get(0).getName(), "Target should have Tavern after swap");
    }

    @Test
    void testHandleActionRedraw() {
        // Test 'action redraw' command for Magician
        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MAGICIAN, CharacterAbilityFactory.createAbility(CharacterType.MAGICIAN)));
        game.setCurrentTurnRank(3); // Magician's rank
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));

        // Add cards to deck for redraw
        districtDeck.addCard(new DistrictCard("Market", Color.GREEN, 2, "", null));
        districtDeck.addCard(new DistrictCard("Castle", Color.YELLOW, 4, "", null));

        boolean result = commandHandler.handleCommand("action redraw 1,2");
        assertTrue(result, "Command should return true");
        assertEquals(2, player.getHand().size(), "Player should have 2 cards after redraw");
        assertFalse(player.getHand().stream().anyMatch(card -> card.getName().equals("Tavern")),
                "Tavern should be discarded");
        assertFalse(player.getHand().stream().anyMatch(card -> card.getName().equals("Temple")),
                "Temple should be discarded");
    }

    @Test
    void testHandleActionDestroy() {
        // Test 'action destroy' command for Warlord
        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.WARLORD, CharacterAbilityFactory.createAbility(CharacterType.WARLORD)));
        game.setCurrentTurnRank(8); // Warlord's rank
        player.addGold(5);
        otherPlayer.addCardToCity(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        // Ensure otherPlayer is not protected by Bishop
        otherPlayer.setCharacter(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        boolean result = commandHandler.handleCommand("action destroy 2 1");
        assertTrue(result, "Command should return true");
        assertEquals(0, otherPlayer.getCity().size(), "Target's district should be destroyed");
        // Tavern cost is 1, Warlord pays cost - 1 = 0 gold (minimum 0)
        assertEquals(5, player.getGold(), "Player should pay 0 gold to destroy (cost 1 - 1)");
    }

    @Test
    void testHandleCommandDebug() {
        // Test 'debug' command
        boolean result = commandHandler.handleCommand("debug");
        assertTrue(result, "Command should return true");
        assertTrue(game.isDebugMode(), "Debug mode should be enabled");
    }

    @Test
    void testHandleCommandHelp() {
        // Test 'help' command
        boolean result = commandHandler.handleCommand("help");
        assertTrue(result, "Command should return true");
    }

    @Test
    void testDisplayDistrictActions_allAbilities() throws Exception {
        // Capture System.out
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Add all possible district cards with abilities
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };

        player.addCardToCity(new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility));
        player.addCardToCity(new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility));
        player.addCardToCity(new DistrictCard("Smithy", Color.PURPLE, 5, "", dummyAbility));
        player.addCardToCity(new DistrictCard("Haunted City", Color.PURPLE, 5, "", dummyAbility));
        player.addCardToCity(new DistrictCard("Lighthouse", Color.PURPLE, 5, "", dummyAbility));
        player.addCardToCity(new DistrictCard("Armory", Color.PURPLE, 5, "", dummyAbility));
        player.addCardToCity(new DistrictCard("Bell Tower", Color.PURPLE, 5, "", dummyAbility));

        // Call the method using reflection (since it's private)
        var method = CommandHandler.class.getDeclaredMethod("displayDistrictActions");
        method.setAccessible(true);
        method.invoke(commandHandler);

        String output = outContent.toString();
        System.setOut(originalOut);

        // Assertions for each action
        assertTrue(output.contains("Laboratory: 'action discard <index>'"), "Should include Laboratory instruction");
        assertTrue(output.contains("Museum: 'action place <index>'"), "Should include Museum instruction");
        assertTrue(output.contains("Smithy: 'action smithy'"), "Should include Smithy instruction");
        assertTrue(output.contains("Haunted City: 'action haunted <color>'"), "Should include Haunted City instruction");
        assertTrue(output.contains("Lighthouse: 'action lighthouse <index>'"), "Should include Lighthouse instruction");
        assertTrue(output.contains("Armory: 'action armory <player number> <district index>'"), "Should include Armory instruction");
        assertTrue(output.contains("Bell Tower: 'action belltower'"), "Should include Bell Tower instruction");
    }

    @Test
    void testDisplayDistrictActions_noAbility() throws Exception {
        // Capture System.out
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Add a card with no ability
        player.addCardToCity(new DistrictCard("Castle", Color.YELLOW, 4, "", null));

        // Call the method using reflection (since it's private)
        var method = CommandHandler.class.getDeclaredMethod("displayDistrictActions");
        method.setAccessible(true);
        method.invoke(commandHandler);

        String output = outContent.toString();
        System.setOut(originalOut);

        // Assert output
        assertTrue(output.contains("You have no districts with special actions available."),
                "Should notify when there are no districts with special actions");
    }

    @Test
    void testFindDistrictForAction_returnsCorrectDistrict() throws Exception {
        // Dummy ability for test
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };

        // Add two city cards, only one supports "discard"
        DistrictCard lab = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);
        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility);
        player.addCardToCity(lab);
        player.addCardToCity(museum);

        // Call private method via reflection
        var method = CommandHandler.class.getDeclaredMethod("findDistrictForAction", String.class);
        method.setAccessible(true);

        // Test for existing action
        DistrictCard result = (DistrictCard) method.invoke(commandHandler, "discard");
        assertNotNull(result, "Should find a district for 'discard' action");
        assertEquals("Laboratory", result.getName());

        // Test for an action with no match
        DistrictCard result2 = (DistrictCard) method.invoke(commandHandler, "nonexistent");
        assertNull(result2, "Should return null for nonexistent action");
    }

    @Test
    void testDisplayAllPlayers_outputFormat() throws Exception {
        // Prepare test: player1 (you) and otherPlayer
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        player.addGold(3);
        player.addCardToCity(new DistrictCard("Castle", Color.YELLOW, 4, "", null));
        otherPlayer.addGold(2); // no hand/cards in city

        // Capture output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Call private method via reflection
        var method = CommandHandler.class.getDeclaredMethod("displayAllPlayers");
        method.setAccessible(true);
        method.invoke(commandHandler);

        System.setOut(originalOut);
        String output = outContent.toString();

        // Should show player (you) with hand, gold, and city; otherPlayer with only gold/city=-
        assertTrue(output.contains("Player 1 (you): cards=1 gold=3 city=Castle [yellow4]"),
                "Should format player 1 (you) with correct details");
        assertTrue(output.contains("Player 2: cards=0 gold=2 city=-"),
                "Should format player 2 with correct details");
    }

    @Test
    void testHandleDistrictAction_noSpecificAction() throws Exception {
        // Prepare output capture
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Reflection call
        var method = CommandHandler.class.getDeclaredMethod("handleDistrictAction", String[].class);
        method.setAccessible(true);

        // Should call displayDistrictActions() and return true
        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true if no specific action is provided");
        assertTrue(outContent.toString().contains("You have no districts with special actions available.")
                || outContent.toString().length() > 0, "Should print available district actions");
    }

    @Test
    void testHandleDistrictAction_noMatchingDistrict() throws Exception {
        // Add a city card with no relevant ability
        player.addCardToCity(new DistrictCard("Castle", Color.YELLOW, 4, "", null));

        // Output capture
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Reflection call
        var method = CommandHandler.class.getDeclaredMethod("handleDistrictAction", String[].class);
        method.setAccessible(true);

        // Should print error and return true
        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true if no district matches");
        assertTrue(outContent.toString().contains("Invalid action or no suitable district found."),
                "Should print error message for no suitable district");
    }

    @Test
    void testHandleDistrictAction_validDistrictAndExecutes() throws Exception {
        // Add a district with a dummy ability whose performAction always returns true
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard lab = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);
        player.addCardToCity(lab);

        // Reflection call for handleDistrictAction
        var method = CommandHandler.class.getDeclaredMethod("handleDistrictAction", String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard"});
        assertTrue(result, "Should return true since ability returns true");
    }

    @Test
    void testHandlePlace_wrongNumberOfArguments() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility);

        // Output capture
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handlePlace", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "place"}, museum);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for wrong number of arguments");
        assertTrue(outContent.toString().contains("Invalid command format"), "Should print usage instructions");
    }

    @Test
    void testHandlePlace_nonNumericArgument() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handlePlace", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "place", "x"}, museum);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for non-numeric argument");
        assertTrue(outContent.toString().contains("Invalid command format"), "Should print usage instructions");
    }

    @Test
    void testHandlePlace_emptyHand() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handlePlace", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "place", "1"}, museum);
        System.setOut(originalOut);

        assertTrue(result, "Should return true if hand is empty");
        assertTrue(outContent.toString().contains("Cannot use Museum: You have no cards in hand to place."));
    }

    @Test
    void testHandlePlace_indexOutOfBounds() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility);

        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null)); // Only one card

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handlePlace", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "place", "2"}, museum);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for index out of bounds");
        assertTrue(outContent.toString().contains("Invalid card index"));
    }

    @Test
    void testHandlePlace_success() throws Exception {
        // Ability always returns false for demo
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return false; }
        };
        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility);

        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null)); // One card

        var method = CommandHandler.class.getDeclaredMethod("handlePlace", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "place", "1"}, museum);

        assertFalse(result, "Should return the result from performAction (false in this case)");
    }

    @Test
    void testHandleDiscard_wrongNumberOfArguments() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard laboratory = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleDiscard", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard"}, laboratory);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for wrong number of arguments");
        assertTrue(outContent.toString().contains("Invalid command format"), "Should print usage instructions");
    }

    @Test
    void testHandleDiscard_nonNumericArgument() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard laboratory = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleDiscard", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard", "x"}, laboratory);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for non-numeric argument");
        assertTrue(outContent.toString().contains("Invalid command format"), "Should print usage instructions");
    }

    @Test
    void testHandleDiscard_emptyHand() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard laboratory = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleDiscard", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard", "1"}, laboratory);
        System.setOut(originalOut);

        assertTrue(result, "Should return true if hand is empty");
        assertTrue(outContent.toString().contains("Cannot use Laboratory: You have no cards in hand to discard."));
    }

    @Test
    void testHandleDiscard_indexOutOfBounds() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard laboratory = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);

        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null)); // Only one card

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleDiscard", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard", "2"}, laboratory);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for index out of bounds");
        assertTrue(outContent.toString().contains("Invalid card index"));
    }

    @Test
    void testHandleDiscard_success() throws Exception {
        // Ability returns false for demonstration
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return false; }
        };
        DistrictCard laboratory = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);

        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null)); // One card

        var method = CommandHandler.class.getDeclaredMethod("handleDiscard", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard", "1"}, laboratory);

        assertFalse(result, "Should return the result from performAction (false in this case)");
    }

    @Test
    void testHandleHaunted_wrongNumberOfArguments() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard hauntedCity = new DistrictCard("Haunted City", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleHaunted", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "haunted"}, hauntedCity);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for wrong number of arguments");
        assertTrue(outContent.toString().contains("Invalid command format. Use: action haunted <color>"), "Should print usage instructions");
    }

    @Test
    void testHandleHaunted_success() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) {
                // Check that the action and color are correct
                assertEquals("haunted", a);
                assertEquals("red", params[0]);
                return false;
            }
        };
        DistrictCard hauntedCity = new DistrictCard("Haunted City", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("handleHaunted", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "haunted", "red"}, hauntedCity);

        assertFalse(result, "Should return the result from performAction (false in this case)");
    }

    @Test
    void testHandleArmory_wrongNumberOfArguments() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard armory = new DistrictCard("Armory", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleArmory", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "armory", "2"}, armory);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for wrong number of arguments");
        assertTrue(outContent.toString().contains("Invalid command format. Use: action armory <player number> <district index>"), "Should print usage instructions");
    }

    @Test
    void testHandleArmory_nonNumericArgument() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard armory = new DistrictCard("Armory", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleArmory", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "armory", "abc", "1"}, armory);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for non-numeric player number");
        assertTrue(outContent.toString().contains("Invalid command format. Use: action armory <player number> <district index>"), "Should print usage instructions");
    }

    @Test
    void testHandleArmory_success() throws Exception {
        // Ability returns false for demo and checks args
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) {
                assertEquals("armory", a);
                assertEquals(2, params[0]); // playerId
                assertEquals(1, params[1]); // districtIndex
                return false;
            }
        };
        DistrictCard armory = new DistrictCard("Armory", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("handleArmory", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "armory", "2", "1"}, armory);

        assertFalse(result, "Should return the result from performAction (false in this case)");
    }

    @Test
    void testHandleLighthouse_wrongNumberOfArguments() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard lighthouse = new DistrictCard("Lighthouse", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleLighthouse", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "lighthouse"}, lighthouse);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for wrong number of arguments");
        assertTrue(outContent.toString().contains("Invalid command format. Use: action lighthouse <index>"), "Should print usage instructions");
    }

    @Test
    void testHandleLighthouse_nonNumericArgument() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard lighthouse = new DistrictCard("Lighthouse", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleLighthouse", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "lighthouse", "x"}, lighthouse);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for non-numeric argument");
        assertTrue(outContent.toString().contains("Invalid command format. Use: action lighthouse <index>"), "Should print usage instructions");
    }

    @Test
    void testHandleLighthouse_success() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) {
                assertEquals("lighthouse", a);
                assertEquals(2, params[0]); // Should receive index 2 if input was "3"
                return false;
            }
        };
        DistrictCard lighthouse = new DistrictCard("Lighthouse", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("handleLighthouse", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "lighthouse", "3"}, lighthouse);

        assertFalse(result, "Should return the result from performAction (false in this case)");
    }

    @Test
    void testHandleSmithy_wrongNumberOfArguments() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard smithy = new DistrictCard("Smithy", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleSmithy", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "smithy", "extra"}, smithy);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for wrong number of arguments");
        assertTrue(outContent.toString().contains("Invalid command format. Use: action smithy"), "Should print usage instructions");
    }

    @Test
    void testHandleSmithy_success() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) {
                assertEquals("smithy", a);
                return false;
            }
        };
        DistrictCard smithy = new DistrictCard("Smithy", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("handleSmithy", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "smithy"}, smithy);

        assertFalse(result, "Should return the result from performAction (false in this case)");
    }

    @Test
    void testHandleBellTower_wrongNumberOfArguments() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard bellTower = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", dummyAbility);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        var method = CommandHandler.class.getDeclaredMethod("handleBellTower", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "belltower", "extra"}, bellTower);
        System.setOut(originalOut);

        assertTrue(result, "Should return true for wrong number of arguments");
        assertTrue(outContent.toString().contains("Invalid command format. Use: action belltower"), "Should print usage instructions");
    }

    @Test
    void testHandleBellTower_success() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) {
                assertEquals("belltower", a);
                return false;
            }
        };
        DistrictCard bellTower = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("handleBellTower", String[].class, DistrictCard.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "belltower"}, bellTower);

        assertFalse(result, "Should return the result from performAction (false in this case)");
    }

    @Test
    void testDestroyDistrict_keepDistrict() throws Exception {
        DistrictCard keep = new DistrictCard("Keep", Color.BLUE, 3, "", null);
        otherPlayer.addCardToCity(keep);

        var method = CommandHandler.class.getDeclaredMethod("destroyDistrict", Player.class, DistrictCard.class, int.class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, otherPlayer, keep, 1);
        System.setOut(originalOut);

        assertFalse(result, "Cannot destroy Keep");
        assertTrue(outContent.toString().contains("Cannot destroy Keep."));
    }

    @Test
    void testDestroyDistrict_notEnoughGold() throws Exception {
        DistrictCard tavern = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        otherPlayer.addCardToCity(tavern);
        player.addGold(0);

        var method = CommandHandler.class.getDeclaredMethod("destroyDistrict", Player.class, DistrictCard.class, int.class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, otherPlayer, tavern, 2);
        System.setOut(originalOut);

        assertFalse(result, "Should return false if not enough gold");
        assertTrue(outContent.toString().contains("Need 2 gold, have 0."));
    }

    @Test
    void testDestroyDistrict_cityIsComplete() throws Exception {
        // Fill city to 8 districts
        for (int i = 0; i < 8; i++)
            otherPlayer.addCardToCity(new DistrictCard("D" + i, Color.YELLOW, 1, "", null));
        DistrictCard district = otherPlayer.getCity().get(0);
        player.addGold(100);

        var method = CommandHandler.class.getDeclaredMethod("destroyDistrict", Player.class, DistrictCard.class, int.class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, otherPlayer, district, 1);
        System.setOut(originalOut);

        assertFalse(result, "Should return false if city is complete (8+ districts)");
        assertTrue(outContent.toString().contains("Cannot destroy: Player 2's city is complete."));
    }

    @Test
    void testDestroyDistrict_bishopProtection() throws Exception {
        DistrictCard tavern = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        otherPlayer.addCardToCity(tavern);
        player.addGold(10);

        CharacterCard bishop = new CharacterCard(CharacterType.BISHOP, null);
        otherPlayer.setCharacter(bishop);
        otherPlayer.setAssassinated(false); // Not assassinated

        var method = CommandHandler.class.getDeclaredMethod("destroyDistrict", Player.class, DistrictCard.class, int.class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, otherPlayer, tavern, 1);
        System.setOut(originalOut);

        assertFalse(result, "Should return false if target is protected by Bishop and not assassinated");
        assertTrue(outContent.toString().contains("Player 2 is protected as Bishop."));
    }

    @Test
    void testDestroyDistrict_success_noGraveyard() throws Exception {
        DistrictCard tavern = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        otherPlayer.addCardToCity(tavern);
        player.addGold(5);

        var method = CommandHandler.class.getDeclaredMethod("destroyDistrict", Player.class, DistrictCard.class, int.class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, otherPlayer, tavern, 2);
        System.setOut(originalOut);

        assertTrue(result, "Should succeed with all rules met");
        assertFalse(otherPlayer.getCity().contains(tavern), "District should be removed from city");
        assertTrue(outContent.toString().contains("Destroyed Tavern from Player 2 for 2 gold."));
        assertTrue(outContent.toString().contains("Player 2's city after destroy: empty"));
    }

    @Test
    void testDestroyDistrict_success_withGraveyardHuman() throws Exception {
        // Add graveyard for another human player (not the acting player)
        Player graveyardPlayer = new HumanPlayer(3, game);
        game.getPlayers().add(graveyardPlayer);

        DistrictAbility graveyardAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard graveyard = new DistrictCard("Graveyard", Color.PURPLE, 5, "", graveyardAbility);
        graveyardPlayer.addCardToCity(graveyard);

        DistrictCard tavern = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        otherPlayer.addCardToCity(tavern);
        player.addGold(5);

        var method = CommandHandler.class.getDeclaredMethod("destroyDistrict", Player.class, DistrictCard.class, int.class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, otherPlayer, tavern, 2);
        System.setOut(originalOut);

        assertTrue(result, "Should succeed and notify graveyard human player");
        assertTrue(outContent.toString().contains("Player 3, use 'action graveyard' to take Tavern for 1 gold."));
    }

    @Test
    void testDestroyDistrict_success_withGraveyardAI() throws Exception {
        // Add graveyard for another AI player (not the acting player)
        Player graveyardAI = new AIPlayer(4, game, new java.util.Random(123L));
        game.getPlayers().add(graveyardAI);

        DistrictAbility graveyardAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) {
                assertEquals("graveyard", a);
                assertEquals("Tavern", ((DistrictCard)params[0]).getName());
                return true;
            }
        };
        DistrictCard graveyard = new DistrictCard("Graveyard", Color.PURPLE, 5, "", graveyardAbility);
        graveyardAI.addCardToCity(graveyard);
        graveyardAI.addGold(5);

        DistrictCard tavern = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        otherPlayer.addCardToCity(tavern);
        player.addGold(5);

        var method = CommandHandler.class.getDeclaredMethod("destroyDistrict", Player.class, DistrictCard.class, int.class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, otherPlayer, tavern, 2);
        System.setOut(originalOut);

        assertTrue(result, "Should succeed and call graveyard AI's ability");
        // No assert for output; logic is in ability's assert above.
    }
    @Test
    void testHandleSwap_wrongNumberOfArguments() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false for wrong number of arguments");
        assertTrue(outContent.toString().contains("Use: action swap <player number>"));
    }

    @Test
    void testHandleSwap_nonNumericArgument() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "x"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false for non-numeric player number");
        assertTrue(outContent.toString().contains("Use: action swap <player number>"));
    }

    @Test
    void testHandleSwap_targetDoesNotExist() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "99"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if target player does not exist");
        assertTrue(outContent.toString().contains("Player 99 does not exist."));
    }

    @Test
    void testHandleSwap_withSelf() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(player.getId())});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if trying to swap with self");
        assertTrue(outContent.toString().contains("You cannot swap hands with yourself."));
    }

    @Test
    void testHandleSwap_playerAssassinated() throws Exception {
        player.setAssassinated(true);

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if player is assassinated");
        assertTrue(outContent.toString().contains("You cannot swap cards while assassinated."));
        player.setAssassinated(false); // Reset for other tests
    }

    @Test
    void testHandleSwap_targetAssassinated() throws Exception {
        otherPlayer.setAssassinated(true);

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if target is assassinated");
        assertTrue(outContent.toString().contains("Cannot swap with assassinated player."));
        otherPlayer.setAssassinated(false); // Reset for other tests
    }

    @Test
    void testHandleSwap_bothHandsEmpty() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Both player and otherPlayer have empty hands
        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if both hands are empty");
        assertTrue(outContent.toString().contains("Both players have empty hands. No swap performed."));
    }

    @Test
    void testHandleSwap_playerHandEmpty() throws Exception {
        // Setup: player hand empty, other has cards
        otherPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        System.setOut(originalOut);

        assertTrue(result, "Should return true and perform swap even if player hand is empty");
        assertTrue(player.getHand().size() == 1 && player.getHand().get(0).getName().equals("Temple"), "Player should now have Temple");
        assertTrue(outContent.toString().contains("Your hand is empty, but you received 1 cards from Player 2."));
        // Clean up
        player.clearHand();
        otherPlayer.clearHand();
    }

    @Test
    void testHandleSwap_targetHandEmpty() throws Exception {
        // Setup: player has cards, target hand empty
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        System.setOut(originalOut);

        assertTrue(result, "Should return true and perform swap even if target hand is empty");
        assertTrue(otherPlayer.getHand().size() == 1 && otherPlayer.getHand().get(0).getName().equals("Tavern"), "Target should now have Tavern");
        assertTrue(outContent.toString().contains("Player 2 has an empty hand, but received 1 cards from you."));
        // Clean up
        player.clearHand();
        otherPlayer.clearHand();
    }

    @Test
    void testHandleSwap_successfulSwap() throws Exception {
        // Setup: both players have cards
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        otherPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        System.setOut(originalOut);

        assertTrue(result, "Should return true and perform a successful swap");
        assertEquals("Temple", player.getHand().get(0).getName(), "Player should now have Temple");
        assertEquals("Tavern", otherPlayer.getHand().get(0).getName(), "Other player should now have Tavern");
        assertTrue(outContent.toString().contains("Swapped hands with Player 2."));
        // Clean up
        player.clearHand();
        otherPlayer.clearHand();
    }
    @Test
    void testHandleSwap_debugMode() throws Exception {
        // Set up: both have cards, debug mode ON
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        otherPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        game.toggleDebugMode(); // Enable debug mode

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        System.setOut(originalOut);

        assertTrue(result, "Should return true and perform a successful swap in debug mode");
        String output = outContent.toString();
        assertTrue(output.contains("DEBUG: Handling swap action:"), "Should include debug output");
        assertTrue(output.contains("DEBUG: After swap - Player"), "Should include after swap debug info");

        // Clean up
        player.clearHand();
        otherPlayer.clearHand();
        if (game.isDebugMode()) game.toggleDebugMode();
    }

    @Test
    void testHandleSwap_debugMode_targetIdException() throws Exception {
        // Set up: debug mode ON, provide invalid player number to simulate exception in debug logging
        game.toggleDebugMode();

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Use an invalid player number (non-numeric) to trigger exception in debug logging
        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "notanumber"});
        System.setOut(originalOut);

        String output = outContent.toString();
        assertFalse(result, "Should return false for non-numeric player id even in debug mode");
        assertTrue(output.contains("DEBUG: Unable to display target hand"), "Should print debug exception message");

        if (game.isDebugMode()) game.toggleDebugMode();
    }

    @Test
    void testHandleSwap_multiCardHands() throws Exception {
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        player.addCardToHand(new DistrictCard("Market", Color.GREEN, 2, "", null));
        otherPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        otherPlayer.addCardToHand(new DistrictCard("Castle", Color.YELLOW, 4, "", null));

        var method = CommandHandler.class.getDeclaredMethod("handleSwap", String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});

        assertTrue(result, "Should return true and perform a successful multi-card swap");
        assertEquals(2, player.getHand().size(), "Player should have 2 cards after swap");
        assertEquals("Temple", player.getHand().get(0).getName());
        assertEquals("Castle", player.getHand().get(1).getName());
        assertEquals(2, otherPlayer.getHand().size(), "Other player should have 2 cards after swap");
        assertEquals("Tavern", otherPlayer.getHand().get(0).getName());
        assertEquals("Market", otherPlayer.getHand().get(1).getName());

        // Clean up
        player.clearHand();
        otherPlayer.clearHand();
    }

    @Test
    void testHandleActionCommand_notTurnPhase() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.SELECTION);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "2"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true if not TURN phase");
        assertTrue(outContent.toString().contains("You can only perform actions during the Turn Phase."));
    }

    @Test
    void testHandleActionCommand_noCharacter() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(null);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "2"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true if character not chosen");
        assertTrue(outContent.toString().contains("You must choose a character before using the action command."));
    }

    @Test
    void testHandleActionCommand_notPlayersTurn() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        game.setCurrentTurnRank(1); // Warlord rank is 8, so this will not match

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", "2", "1"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true if not the player's turn");
        assertTrue(outContent.toString().contains("It is not your turn to perform actions."));
    }

    @Test
    void testHandleActionCommand_missingActionArgument() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MAGICIAN, null));
        game.setCurrentTurnRank(3); // Magician rank

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true if missing action argument");
        assertTrue(outContent.toString().contains("Invalid action command. Use: action <action> [parameters]"));
    }

    @Test
    void testHandleActionCommand_magician() throws Exception {
        // We'll use the Magician and rely on handleMagicianAction's default
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MAGICIAN, null));
        game.setCurrentTurnRank(3);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "2"});
        System.setOut(originalOut);

        assertTrue(result, "Should return value of handleMagicianAction (default is true)");
        assertTrue(outContent.toString().contains("You may do 'action swap <player number>' to swap your hand with the given player"));
    }

    @Test
    void testHandleActionCommand_warlord() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        game.setCurrentTurnRank(8);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", "2", "1"});
        System.setOut(originalOut);

        assertTrue(result, "Should return value of handleWarlordAction (default is true)");
        assertTrue(outContent.toString().contains("You may do 'action destroy <player number> <district index>'"));
    }

    @Test
    void testHandleActionCommand_hasDistrictAction() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        // Set up a dummy character type not covered by cases, and give a district with an ability
        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MERCHANT, null));
        game.setCurrentTurnRank(6);

        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard laboratory = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);
        player.addCardToCity(laboratory);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "discard", "1"});
        System.setOut(originalOut);

        assertTrue(result, "Should return value of handleDistrictAction (default is true)");
    }

    @Test
    void testHandleActionCommand_noDistrictAction() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MERCHANT, null));
        game.setCurrentTurnRank(6);

        // Ensure player has city with no district abilities
        player.getCity().clear();

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "foo"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true and print message when no district with ability");
        assertTrue(outContent.toString().contains("No special action available for this character, and you have no districts with abilities."));
    }

    @Test
    void testHandleActionCommand_debugMode() throws Exception {
        // Tests debug printout
        var method = CommandHandler.class.getDeclaredMethod("handleActionCommand", String[].class);
        method.setAccessible(true);

        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MAGICIAN, null));
        game.setCurrentTurnRank(3);
        game.toggleDebugMode();

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "2"});
        System.setOut(originalOut);

        assertTrue(result, "Should return value of handleMagicianAction (default is true)");
        assertTrue(outContent.toString().contains("DEBUG: Handling action command:"), "Should print debug output");

        if (game.isDebugMode()) game.toggleDebugMode();
    }

    @Test
    void testExecuteDistrictAction_discard() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard laboratory = new DistrictCard("Laboratory", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        // We rely on handleDiscard always returning true with our dummy setup
        boolean result = (boolean) method.invoke(commandHandler, laboratory, "discard", new String[]{"action", "discard", "1"});
        assertTrue(result, "Should delegate to handleDiscard and return its result");
    }

    @Test
    void testExecuteDistrictAction_place() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, museum, "place", new String[]{"action", "place", "1"});
        assertTrue(result, "Should delegate to handlePlace and return its result");
    }

    @Test
    void testExecuteDistrictAction_smithy() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard smithy = new DistrictCard("Smithy", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, smithy, "smithy", new String[]{"action", "smithy"});
        assertTrue(result, "Should delegate to handleSmithy and return its result");
    }

    @Test
    void testExecuteDistrictAction_haunted() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard haunted = new DistrictCard("Haunted City", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, haunted, "haunted", new String[]{"action", "haunted", "red"});
        assertTrue(result, "Should delegate to handleHaunted and return its result");
    }

    @Test
    void testExecuteDistrictAction_graveyard() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard graveyard = new DistrictCard("Graveyard", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, graveyard, "graveyard", new String[]{"action", "graveyard"});
        System.setOut(originalOut);

        assertTrue(result, "Should print and return true for graveyard case");
        assertTrue(outContent.toString().contains("Graveyard can only be used when a district is destroyed by the Warlord."));
    }

    @Test
    void testExecuteDistrictAction_lighthouse() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard lighthouse = new DistrictCard("Lighthouse", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, lighthouse, "lighthouse", new String[]{"action", "lighthouse", "1"});
        assertTrue(result, "Should delegate to handleLighthouse and return its result");
    }

    @Test
    void testExecuteDistrictAction_armory() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard armory = new DistrictCard("Armory", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, armory, "armory", new String[]{"action", "armory", "2", "1"});
        assertTrue(result, "Should delegate to handleArmory and return its result");
    }

    @Test
    void testExecuteDistrictAction_belltower() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard belltower = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, belltower, "belltower", new String[]{"action", "belltower"});
        assertTrue(result, "Should delegate to handleBellTower and return its result");
    }

    @Test
    void testExecuteDistrictAction_defaultCase() throws Exception {
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard strange = new DistrictCard("Unknown", Color.PURPLE, 5, "", dummyAbility);

        var method = CommandHandler.class.getDeclaredMethod("executeDistrictAction", DistrictCard.class, String.class, String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, strange, "notarealaction", new String[]{"action", "notarealaction"});
        System.setOut(originalOut);

        assertTrue(result, "Should print and return true for invalid action");
        assertTrue(outContent.toString().contains("Invalid action for this district."));
    }

    @Test
    void testHandleMagicianAction_debugMode() throws Exception {
        // Only checks debug printout path
        game.toggleDebugMode();

        var method = CommandHandler.class.getDeclaredMethod("handleMagicianAction", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        player.setPerformedSpecialAction(false);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", "2"});
        System.setOut(originalOut);

        assertTrue(result, "Should process and print debug output");
        assertTrue(outContent.toString().contains("DEBUG: Handling Magician action:"), "Should print debug");
        if (game.isDebugMode()) game.toggleDebugMode();
    }

    @Test
    void testHandleMagicianAction_missingArgument() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleMagicianAction", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        player.setPerformedSpecialAction(false);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true if missing argument");
        assertTrue(outContent.toString().contains("Invalid action for Magician"));
    }

    @Test
    void testHandleMagicianAction_invalidAction() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleMagicianAction", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        player.setPerformedSpecialAction(false);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "foo"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true for invalid Magician action");
        assertTrue(outContent.toString().contains("Invalid action for Magician"));
    }

    @Test
    void testHandleMagicianAction_swapSuccess() throws Exception {
        // This will call handleSwap, which is tested elsewhere
        player.setPerformedSpecialAction(false);

        // Setup for swap: both players have cards
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        otherPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));

        var method = CommandHandler.class.getDeclaredMethod("handleMagicianAction", String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "swap", String.valueOf(otherPlayer.getId())});
        assertTrue(result, "Should process swap and set performedSpecialAction to true");
        assertTrue(player.hasPerformedSpecialAction(), "Should mark action as performed");

        // Clean up
        player.setPerformedSpecialAction(false);
        player.clearHand();
        otherPlayer.clearHand();
    }

    @Test
    void testHandleMagicianAction_redrawSuccess() throws Exception {
        // This will call handleRedraw, which is tested elsewhere
        player.setPerformedSpecialAction(false);

        // Setup for redraw: player must have cards in hand and deck has cards
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        districtDeck.addCard(new DistrictCard("Market", Color.GREEN, 2, "", null));
        districtDeck.addCard(new DistrictCard("Castle", Color.YELLOW, 4, "", null));

        var method = CommandHandler.class.getDeclaredMethod("handleMagicianAction", String[].class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw", "1,2"});
        assertTrue(result, "Should process redraw and set performedSpecialAction to true");
        assertTrue(player.hasPerformedSpecialAction(), "Should mark action as performed");

        // Clean up
        player.setPerformedSpecialAction(false);
        player.clearHand();
        districtDeck.clear();
    }

    @Test
    void testHandleCommand_nullInput() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = commandHandler.handleCommand(null);

        System.setOut(originalOut);
        assertTrue(result);
        assertTrue(outContent.toString().contains("Invalid command. Type 'help' for available commands."));
    }

    @Test
    void testHandleCommand_emptyInput() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = commandHandler.handleCommand("   ");

        System.setOut(originalOut);
        assertTrue(result);
        assertTrue(outContent.toString().contains("Invalid command. Type 'help' for available commands."));
    }

    @Test
    void testHandleCommand_unknownCommand() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = commandHandler.handleCommand("foobar");

        System.setOut(originalOut);
        assertTrue(result);
        assertTrue(outContent.toString().contains("Unknown command: foobar"));
    }

    @Test
    void testHandleCommand_T() {
        assertTrue(commandHandler.handleCommand("t"), "T should always return true");
    }

    @Test
    void testHandleCommand_hand() {
        player.addGold(3);
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));

        boolean result = commandHandler.handleCommand("hand");
        assertTrue(result);
    }

    @Test
    void testHandleCommand_gold() {
        player.addGold(5);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = commandHandler.handleCommand("gold");

        System.setOut(originalOut);
        assertTrue(result);
        assertTrue(outContent.toString().contains("You have 5 gold."));
    }

    @Test
    void testHandleCommand_build() {
        // BuildCommand must be a mock or simple stub, or else ensure buildCommand.execute returns true for this
        // Here we just test that buildCommand.execute is called (see your own coverage).
        boolean result = commandHandler.handleCommand("build someparam");
        assertTrue(result); // Adjust as appropriate for your BuildCommand implementation
    }

    @Test
    void testHandleCommand_citadel() {
        // Similar as above, for citadelCommand
        boolean result = commandHandler.handleCommand("citadel someparam");
        assertTrue(result);
    }

    @Test
    void testHandleCommand_list_city() {
        assertTrue(commandHandler.handleCommand("list"));
        assertTrue(commandHandler.handleCommand("city"));
    }

    @Test
    void testHandleCommand_action() {
        // This will hit handleActionCommand; tested elsewhere, just check the call
        game.setCurrentPhase(Game.GamePhase.TURN);
        player.setCharacter(new CharacterCard(CharacterType.MAGICIAN, null));
        game.setCurrentTurnRank(3);
        boolean result = commandHandler.handleCommand("action swap 2");
        assertTrue(result);
    }

    @Test
    void testHandleCommand_info() {
        // InfoCommand must be stubbed/mocked for full coverage, or just check the call
        boolean result = commandHandler.handleCommand("info 1");
        assertTrue(result);
    }

    @Test
    void testHandleCommand_end() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = commandHandler.handleCommand("end");

        System.setOut(originalOut);
        assertFalse(result, "End should return false");
        assertTrue(outContent.toString().contains("You ended your turn."));
    }

    @Test
    void testHandleCommand_all() {
        // This should print all player status
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = commandHandler.handleCommand("all");

        System.setOut(originalOut);
        assertTrue(result);
        assertTrue(outContent.toString().contains("Player"));
    }

    @Test
    void testHandleCommand_save() {
        boolean result = commandHandler.handleCommand("save");
        assertTrue(result);
    }

    @Test
    void testHandleCommand_load() {
        boolean result = commandHandler.handleCommand("load");
        assertTrue(result);
    }

    @Test
    void testHandleCommand_debug() {
        boolean initial = game.isDebugMode();
        boolean result = commandHandler.handleCommand("debug");
        assertTrue(result);
        assertTrue(game.isDebugMode() != initial); // Should toggle debug mode
    }

    @Test
    void testHandleCommand_help() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = commandHandler.handleCommand("help");

        System.setOut(originalOut);
        assertTrue(result);
        assertTrue(outContent.toString().contains("Available Commands:"));
    }

    @Test
    void testHandleCommand_defaultCase() {
        // There is no unhandled command if Command enum covers all
        // But let's test with a non-standard command to see default handling
        // (If your enum ever expands, this test will be helpful)
        // If "xyz" is not a real command keyword, this is already covered by unknownCommand
        // But if you add a dummy Command with a "notimplemented" keyword, test it here.
    }

    @Test
    void testCalculateDestroyCost_noGreatWall() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("calculateDestroyCost", Player.class, DistrictCard.class);
        method.setAccessible(true);

        // No debug, no Great Wall
        DistrictCard tavern = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        otherPlayer.getCity().clear();

        int result = (int) method.invoke(commandHandler, otherPlayer, tavern);
        assertEquals(0, result); // Tavern cost 1 - 1 = 0, min is 0
    }

    @Test
    void testCalculateDestroyCost_withGreatWallDestroyingOther() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("calculateDestroyCost", Player.class, DistrictCard.class);
        method.setAccessible(true);

        // No debug, has Great Wall, destroying non-Great Wall
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard greatWall = new DistrictCard("Great Wall", Color.PURPLE, 6, "", dummyAbility);
        DistrictCard castle = new DistrictCard("Castle", Color.YELLOW, 4, "", null);

        otherPlayer.getCity().clear();
        otherPlayer.addCardToCity(greatWall);

        int result = (int) method.invoke(commandHandler, otherPlayer, castle);
        assertEquals(4 - 1 + 1, result); // Castle cost 4 - 1 + 1 (for Great Wall) = 4
    }

    @Test
    void testCalculateDestroyCost_withGreatWallDestroyingItself() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("calculateDestroyCost", Player.class, DistrictCard.class);
        method.setAccessible(true);

        // Has Great Wall, destroying the Great Wall itself
        DistrictAbility dummyAbility = new DistrictAbility() {
            public void execute(Player p, Game g, DistrictCard c) {}
            public int calculateBonus(Player p, Game g, DistrictCard c) { return 0; }
            public boolean performAction(Player p, Game g, DistrictCard c, String a, Object... params) { return true; }
        };
        DistrictCard greatWall = new DistrictCard("Great Wall", Color.PURPLE, 6, "", dummyAbility);

        otherPlayer.getCity().clear();
        otherPlayer.addCardToCity(greatWall);

        int result = (int) method.invoke(commandHandler, otherPlayer, greatWall);
        assertEquals(6 - 1, result); // Great Wall cost 6 - 1 = 5 (no extra for itself)
    }

    @Test
    void testCalculateDestroyCost_debugMode() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("calculateDestroyCost", Player.class, DistrictCard.class);
        method.setAccessible(true);

        game.toggleDebugMode(); // Enable debug mode

        DistrictCard tavern = new DistrictCard("Tavern", Color.GREEN, 1, "", null);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        int result = (int) method.invoke(commandHandler, otherPlayer, tavern);
        System.setOut(originalOut);

        assertEquals(0, result); // Tavern cost 1 - 1 = 0, min is 0
        assertTrue(outContent.toString().contains("DEBUG: Calculating destroy cost for district: Tavern"));
        if (game.isDebugMode()) game.toggleDebugMode();
    }

    @Test
    void testCalculateDestroyCost_negativeCost() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("calculateDestroyCost", Player.class, DistrictCard.class);
        method.setAccessible(true);

        // Test with a custom 0-cost district, should clamp to 0
        DistrictCard freeDistrict = new DistrictCard("Hut", Color.BLUE, 0, "", null);

        otherPlayer.getCity().clear();

        int result = (int) method.invoke(commandHandler, otherPlayer, freeDistrict);
        assertEquals(0, result); // 0 - 1 = -1, but clamp to 0
    }

    @Test
    void testHandleRedraw_invalidArgs() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleRedraw", String[].class);
        method.setAccessible(true);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false for invalid argument count");
        assertTrue(outContent.toString().contains("Invalid command format"));
    }

    @Test
    void testHandleRedraw_emptyHand() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleRedraw", String[].class);
        method.setAccessible(true);

        player.clearHand();

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw", "1"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if hand is empty");
        assertTrue(outContent.toString().contains("Cannot redraw: You have no cards in hand to discard."));
    }

    @Test
    void testHandleRedraw_emptyDeck() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleRedraw", String[].class);
        method.setAccessible(true);

        player.clearHand();
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        districtDeck.clear(); // No cards

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw", "1"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if deck is empty");
        assertTrue(outContent.toString().contains("Cannot redraw: Deck is empty."));
    }

    @Test
    void testHandleRedraw_invalidCardIndex() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleRedraw", String[].class);
        method.setAccessible(true);

        player.clearHand();
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        districtDeck.addCard(new DistrictCard("Market", Color.GREEN, 2, "", null));

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw", "2"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false for out-of-bounds index");
        assertTrue(outContent.toString().contains("Invalid card index: 2. Valid indices are 1 to 1."));
    }

    @Test
    void testHandleRedraw_nonNumericIndex() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleRedraw", String[].class);
        method.setAccessible(true);

        player.clearHand();
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        districtDeck.addCard(new DistrictCard("Market", Color.GREEN, 2, "", null));

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw", "x"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false for non-numeric index");
        assertTrue(outContent.toString().contains("Invalid command format"));
    }

    @Test
    void testHandleRedraw_notEnoughCardsInDeck() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleRedraw", String[].class);
        method.setAccessible(true);

        player.clearHand();
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        player.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        // Only one card to draw
        districtDeck.clear();
        districtDeck.addCard(new DistrictCard("Market", Color.GREEN, 2, "", null));

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw", "1,2"});
        System.setOut(originalOut);

        assertFalse(result, "Should return false if not enough cards in deck to redraw");
        assertTrue(outContent.toString().contains("Not enough cards in deck to redraw. Need 2 cards. Cards restored."));
    }

    @Test
    void testHandleRedraw_debugMode() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleRedraw", String[].class);
        method.setAccessible(true);

        game.toggleDebugMode();

        player.clearHand();
        player.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        districtDeck.clear();
        districtDeck.addCard(new DistrictCard("Market", Color.GREEN, 2, "", null));

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "redraw", "1"});
        System.setOut(originalOut);

        assertTrue(result, "Should return true in debug mode for valid redraw");
        assertTrue(outContent.toString().contains("DEBUG: Handling redraw action: action redraw 1"));
        assertTrue(outContent.toString().contains("DEBUG: Before redraw - Player hand: Tavern"));
        assertTrue(outContent.toString().contains("DEBUG: After redraw - Player hand: Market"));
        if (game.isDebugMode()) game.toggleDebugMode();

        player.clearHand();
        districtDeck.clear();
    }

    @Test
    void testCanPerformAction_Laboratory() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard lab = new DistrictCard("Laboratory", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, lab, "discard"));
        assertFalse((boolean) method.invoke(commandHandler, lab, "place"));
    }

    @Test
    void testCanPerformAction_Museum() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard museum = new DistrictCard("Museum", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, museum, "place"));
        assertFalse((boolean) method.invoke(commandHandler, museum, "discard"));
    }

    @Test
    void testCanPerformAction_Smithy() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard smithy = new DistrictCard("Smithy", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, smithy, "smithy"));
        assertFalse((boolean) method.invoke(commandHandler, smithy, "place"));
    }

    @Test
    void testCanPerformAction_HauntedCity() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard haunted = new DistrictCard("Haunted City", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, haunted, "haunted"));
        assertFalse((boolean) method.invoke(commandHandler, haunted, "discard"));
    }

    @Test
    void testCanPerformAction_Graveyard() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard graveyard = new DistrictCard("Graveyard", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, graveyard, "graveyard"));
        assertFalse((boolean) method.invoke(commandHandler, graveyard, "discard"));
    }

    @Test
    void testCanPerformAction_Lighthouse() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard lighthouse = new DistrictCard("Lighthouse", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, lighthouse, "lighthouse"));
        assertFalse((boolean) method.invoke(commandHandler, lighthouse, "discard"));
    }

    @Test
    void testCanPerformAction_Armory() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard armory = new DistrictCard("Armory", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, armory, "armory"));
        assertFalse((boolean) method.invoke(commandHandler, armory, "discard"));
    }

    @Test
    void testCanPerformAction_BellTower() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard belltower = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", null);

        assertTrue((boolean) method.invoke(commandHandler, belltower, "belltower"));
        assertFalse((boolean) method.invoke(commandHandler, belltower, "discard"));
    }

    @Test
    void testCanPerformAction_none() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("canPerformAction", DistrictCard.class, String.class);
        method.setAccessible(true);

        DistrictCard random = new DistrictCard("Foo", Color.PURPLE, 5, "", null);

        assertFalse((boolean) method.invoke(commandHandler, random, "bar"));
    }
    @Test
    void testHandleWarlordAction_debugMode() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleWarlordAction", String[].class);
        method.setAccessible(true);

        // Setup
        game.toggleDebugMode();
        player.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        player.setPerformedSpecialAction(false);
        player.setAssassinated(false);

        // Add district to other player
        otherPlayer.clearCity();
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        otherPlayer.addCardToCity(card);

        // Valid destroy
        String[] parts = {"action", "destroy", String.valueOf(otherPlayer.getId()), "1"};
        player.addGold(1);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream orig = System.out;
        System.setOut(new PrintStream(out));
        boolean result = (boolean) method.invoke(commandHandler, (Object) parts);
        System.setOut(orig);

        assertTrue(result);
        assertTrue(out.toString().contains("DEBUG: Handling Warlord action"));
        assertTrue(out.toString().contains("DEBUG: Calculated destroy cost:"));
        // Reset debug mode
        game.toggleDebugMode();
    }

    @Test
    void testHandleWarlordAction_wrongParts() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleWarlordAction", String[].class);
        method.setAccessible(true);

        player.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        player.setPerformedSpecialAction(false);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream orig = System.out;
        System.setOut(new PrintStream(out));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy"});
        System.setOut(orig);

        assertTrue(result);
        assertTrue(out.toString().contains("Use: action destroy <player number> <district index>"));
    }

    @Test
    void testHandleWarlordAction_assassinated() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleWarlordAction", String[].class);
        method.setAccessible(true);

        player.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        player.setPerformedSpecialAction(false);
        player.setAssassinated(true);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream orig = System.out;
        System.setOut(new PrintStream(out));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", "2", "1"});
        System.setOut(orig);

        assertTrue(result);
        assertTrue(out.toString().contains("Cannot destroy while assassinated."));
        player.setAssassinated(false); // cleanup
    }

    @Test
    void testHandleWarlordAction_targetInvalid() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleWarlordAction", String[].class);
        method.setAccessible(true);

        player.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        player.setPerformedSpecialAction(false);

        // Not enough arguments
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream orig = System.out;
        System.setOut(new PrintStream(out));
        boolean result1 = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy"});
        System.setOut(orig);

        assertTrue(result1);

        // Target not found
        System.setOut(new PrintStream(out = new ByteArrayOutputStream()));
        boolean result2 = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", "999", "1"});
        System.setOut(orig);

        assertTrue(result2);
        assertTrue(out.toString().contains("Invalid player or district index."));

        // Target is self
        System.setOut(new PrintStream(out = new ByteArrayOutputStream()));
        player.clearCity();
        player.addCardToCity(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        boolean result3 = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", String.valueOf(player.getId()), "1"});
        System.setOut(orig);

        assertTrue(result3);
        assertTrue(out.toString().contains("Invalid player or district index."));

        // Target's city is empty
        System.setOut(new PrintStream(out = new ByteArrayOutputStream()));
        otherPlayer.clearCity();
        boolean result4 = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", String.valueOf(otherPlayer.getId()), "1"});
        System.setOut(orig);

        assertTrue(result4);
        assertTrue(out.toString().contains("Invalid player or district index."));

        // District index out of range
        System.setOut(new PrintStream(out = new ByteArrayOutputStream()));
        otherPlayer.clearCity();
        otherPlayer.addCardToCity(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        boolean result5 = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", String.valueOf(otherPlayer.getId()), "5"});
        System.setOut(orig);

        assertTrue(result5);
        assertTrue(out.toString().contains("Invalid player or district index."));
    }

    @Test
    void testHandleWarlordAction_numberFormatException() throws Exception {
        var method = CommandHandler.class.getDeclaredMethod("handleWarlordAction", String[].class);
        method.setAccessible(true);

        player.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        player.setPerformedSpecialAction(false);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream orig = System.out;
        System.setOut(new PrintStream(out));

        boolean result = (boolean) method.invoke(commandHandler, (Object) new String[]{"action", "destroy", "a", "b"});
        System.setOut(orig);

        assertTrue(result);
        assertTrue(out.toString().contains("Use: action destroy <player number> <district index>"));
    }

}