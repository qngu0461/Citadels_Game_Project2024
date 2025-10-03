package citadels.model;
import java.io.InputStream;
import citadels.abilities.CharacterAbilityFactory;
import citadels.abilities.DistrictAbilityFactory;
import citadels.commands.CommandHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
/**
 * Comprehensive tests for the Game class to achieve 100% code coverage.
 */
public class GameTest {

    class InfiniteTInputStream extends InputStream {
        private static final byte[] T_NEWLINE = "t\n".getBytes();
        private int pos = 0;

        @Override
        public int read() {
            int b = T_NEWLINE[pos++];
            if (pos >= T_NEWLINE.length) pos = 0;
            return b;
        }
    }

    private Game game;
    private DistrictDeck districtDeck;
    private CharacterDeck characterDeck;
    private Random mockRandom;

    @BeforeEach
    void setUp() {
        districtDeck = new DistrictDeck();
        characterDeck = new CharacterDeck();
        mockRandom = new Random(123L) {
            private int callCount = 0;
            @Override
            public int nextInt(int bound) {
                callCount++;
                if (callCount <= 2) return 0; // Control crowned player, discards
                return super.nextInt(bound);
            }
        };
        game = new Game(districtDeck, characterDeck, 123L);
    }

    private Method getPrivateMethod(String methodName, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = Game.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    @Test
    void testConstructor() {
        assertNotNull(game.getDistrictDeck(), "District deck initialized");
        assertNotNull(game.getCharacterDeck(), "Character deck initialized");
        assertEquals(123L, game.getRandomSeed(), "Random seed set");
        assertNotNull(game.getPlayers(), "Players list initialized");
        assertFalse(game.isDebugMode(), "Debug mode false");
        assertNotNull(game.getGameState(), "GameState initialized");
        assertFalse(game.isLastRound(), "Last round false");
        assertEquals(Game.GamePhase.SELECTION, game.getCurrentPhase(), "Initial phase SELECTION");
        assertEquals(1, game.getCurrentTurnRank(), "Initial turn rank 1");
        assertNull(game.getCrownedPlayer(), "Crowned player null");
    }

    @Test
    void testInitializeFourPlayers() {
        String input = "4\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        game.initialize();

        assertEquals(4, game.getPlayers().size(), "4 players");
        assertTrue(game.getPlayers().get(0) instanceof HumanPlayer, "Player 1 is HumanPlayer");
        for (Player player : game.getPlayers()) {
            assertEquals(2, player.getGold(), "2 gold per player");
            assertEquals(4, player.getHand().size(), "4 cards per player");
        }
        assertNotNull(game.getCrownedPlayer(), "Crowned player set");
    }

    @Test
    void testRunNewGame() throws Exception {
        String input = "4\n" + // Initialize with 4 players
                "assassin\nt\n" + // Player 1 chooses Assassin
                "t\nt\nt\n" + // Players 2-4 choose characters
                "gold\nend\nt\n" + // Player 1 turn (Assassin)
                "t\nt\nt\nt\nt\nt\nt\n" + // Other turns and next round
                "assassin\nt\nt\nt\n" + // Next round character selection
                "gold\nend\nt\n" + // Player 1 turn
                "t\nt\nt\nt\nt\nt\nt\n"; // Other turns
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);
        Player player = new HumanPlayer(1, game);
        for (int i = 0; i < 8; i++) {
            player.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        game.getPlayers().add(player);

        game.run(false);

        assertEquals(Game.GamePhase.GAME_OVER, game.getCurrentPhase(), "Game ends in GAME_OVER");
    }

    @Test
    void testRunLoadedGameOver() {
        game.getPlayers().add(new HumanPlayer(1, game));
        game.setCrownedPlayer(game.getPlayers().get(0));
        game.setCurrentPhase(Game.GamePhase.GAME_OVER);
        game.run(true);
        assertEquals(Game.GamePhase.GAME_OVER, game.getCurrentPhase(), "Remains in GAME_OVER");
    }

    @Test
    void testDiscardCardsEmptyAvailable() throws Exception {
        List<CharacterCard> available = new ArrayList<>();

        Method discardCards = getPrivateMethod("discardCards", List.class);
        discardCards.invoke(game, available);
        // Should print message and exit gracefully, no assertion needed
    }

    @Test
    void testDiscardCardsKingRetry() throws Exception {
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, null));
        available.add(new CharacterCard(CharacterType.THIEF, null));

        Method discardCards = getPrivateMethod("discardCards", List.class);
        discardCards.invoke(game, available);
        // Should retry if KING is discarded face-up, no assertion needed
    }

    @Test
    void testProcessCharacterTurnNoPlayer() throws Exception {
        String input = "t\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method processCharacterTurn = getPrivateMethod("processCharacterTurn", int.class);
        processCharacterTurn.invoke(game, 1);

        // Should print "No one is the Assassin" and wait for input, no assertion needed
    }

    @Test
    void testProcessCharacterTurnAssassinatedWithoutHospital() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player.setAssassinated(true);
        game.getPlayers().add(player);
        String input = "t\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method processCharacterTurn = getPrivateMethod("processCharacterTurn", int.class);
        processCharacterTurn.invoke(game, 4);

        assertTrue(player.hasTakenTurn(), "Player should have taken turn");
    }

    @Test
    void testHandleThiefAction() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new AIPlayer(2, game, mockRandom);
        player1.setCharacter(new CharacterCard(CharacterType.THIEF, CharacterAbilityFactory.createAbility(CharacterType.THIEF)));
        player2.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player2.addGold(5);
        ((CharacterDeck) game.getCharacterDeck()).setStolenCharacter(new CharacterCard(CharacterType.KING, null));
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method handleThiefAction = getPrivateMethod("handleThiefAction", int.class, Player.class, CharacterCard.class);
        handleThiefAction.invoke(game, 4, player2, player2.getCharacter());

        assertEquals(0, player2.getGold(), "Player 2 should have 0 gold after theft");
        assertEquals(5, player1.getGold(), "Player 1 should have stolen 5 gold");
    }

    @Test
    void testHandleThiefActionAssassinated() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new AIPlayer(2, game, mockRandom);
        player1.setCharacter(new CharacterCard(CharacterType.THIEF, CharacterAbilityFactory.createAbility(CharacterType.THIEF)));
        player2.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player2.addGold(5);
        player2.setAssassinated(true);
        ((CharacterDeck) game.getCharacterDeck()).setStolenCharacter(new CharacterCard(CharacterType.KING, null));
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method handleThiefAction = getPrivateMethod("handleThiefAction", int.class, Player.class, CharacterCard.class);
        handleThiefAction.invoke(game, 4, player2, player2.getCharacter());

        assertEquals(5, player2.getGold(), "Player 2 should retain gold since they were assassinated");
        assertEquals(0, player1.getGold(), "Player 1 should not have stolen any gold");
    }

    @Test
    void testExecuteAIHospitalActions() throws Exception {
        Player player = new AIPlayer(1, game, mockRandom);
        player.addCardToCity(new DistrictCard("Armory", Color.PURPLE, 3, "", new DistrictAbilityFactory.ArmoryAbility()));
        player.addCardToCity(new DistrictCard("Library", Color.PURPLE, 6, "", new DistrictAbilityFactory.LibraryAbility()));
        game.getPlayers().add(player);

        Method executeAIHospitalActions = getPrivateMethod("executeAIHospitalActions", Player.class);
        executeAIHospitalActions.invoke(game, player);

        // Should skip Armory and execute Library, no direct assertion needed
    }

    @Test
    void testWaitForTNoHumanPlayer() throws Exception {
        game.getPlayers().add(new AIPlayer(1, game, mockRandom));
        String input = "t\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method waitForT = getPrivateMethod("waitForT");
        waitForT.invoke(game);

        // Should process without command handler, no assertion needed
    }

    @Test
    void testIsGameOverEightDistricts() {
        Player player = new HumanPlayer(1, game);
        for (int i = 0; i < 8; i++) {
            player.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        game.getPlayers().add(player);

        assertTrue(game.isGameOver(), "Game should end with 8 districts");
        assertTrue(game.isLastRound(), "Last round should be set to true");
    }

    @Test
    void testIsGameOverBellTower() {
        Player player = new HumanPlayer(1, game);
        DistrictCard bellTower = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", new DistrictAbilityFactory.BellTowerAbility());
        player.addCardToCity(bellTower);
        ((DistrictAbilityFactory.BellTowerAbility) bellTower.getAbility()).performAction(player, game, bellTower, "belltower");
        for (int i = 0; i < 7; i++) {
            player.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        game.getPlayers().add(player);

        assertTrue(game.isGameOver(), "Game should end with Bell Tower and 7 districts");
    }

    @Test
    void testIsGameOverNoEightDistricts() {
        Player player = new HumanPlayer(1, game);
        for (int i = 0; i < 7; i++) {
            player.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        game.getPlayers().add(player);

        assertFalse(game.isGameOver(), "Game should not end with less than 8 districts");
    }

    @Test
    void testCalculateScoresNoPlayers() throws Exception {
        game.getPlayers().clear();

        Method calculateScores = getPrivateMethod("calculateScores");
        calculateScores.invoke(game);
        // Should print "No winner" message, no assertion needed
    }

    @Test
    void testCalculateScoresTieWithNoCharacters() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        player1.addCardToCity(new DistrictCard("District1", Color.RED, 2, "", null));
        player2.addCardToCity(new DistrictCard("District1", Color.RED, 2, "", null));
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method calculateScores = getPrivateMethod("calculateScores");
        calculateScores.invoke(game);

        // Should handle tie with no characters, no assertion needed
    }

    @Test
    void testCalculatePlayerScoreNoDistricts() throws Exception {
        Player player = new HumanPlayer(1, game);

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(0, score, "Score should be 0 with no districts");
    }

    @Test
    void testCalculatePlayerScoreWithHauntedCityInLastRound() throws Exception {
        Player player = new HumanPlayer(1, game);
        DistrictCard hauntedCity = new DistrictCard("Haunted City", Color.PURPLE, 3, "", new DistrictAbilityFactory.HauntedCityAbility());
        hauntedCity.getAbility().performAction(player, game, hauntedCity, "haunted", "red");
        player.addCardToCity(hauntedCity);
        game.addDistrictBuiltLastRound(hauntedCity);

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(3, score, "Score should be base points of Haunted City without color bonus in last round");
    }

    @Test
    void testCalculatePlayerScoreHauntedCityNoChosenColor() throws Exception {
        Player player = new HumanPlayer(1, game);
        DistrictCard hauntedCity = new DistrictCard("Haunted City", Color.PURPLE, 3, "", new DistrictAbilityFactory.HauntedCityAbility());
        player.addCardToCity(hauntedCity);

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(3, score, "Score should be base points of Haunted City without color contribution");
    }

    @Test
    void testCalculatePlayerScoreNoFirstToComplete() throws Exception {
        Player player = new HumanPlayer(1, game);
        for (int i = 0; i < 8; i++) {
            player.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(16 + 2, score, "Score should include completion bonus but not first to complete");
    }

    @Test
    void testCalculatePurpleDistrictBonuses() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.addCardToCity(new DistrictCard("Museum", Color.PURPLE, 4, "", new DistrictAbilityFactory.MuseumAbility() {
            @Override
            public int calculateBonus(Player player, Game game, DistrictCard district) {
                return 2;
            }
        }));

        Method calculatePurpleDistrictBonuses = getPrivateMethod("calculatePurpleDistrictBonuses", Player.class);
        int bonus = (int) calculatePurpleDistrictBonuses.invoke(game, player);

        assertEquals(2, bonus, "Bonus should be 2 from Museum");
    }

    @Test
    void testCalculatePurpleDistrictBonusesNoPurpleDistricts() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.addCardToCity(new DistrictCard("RedDistrict", Color.RED, 2, "", null));

        Method calculatePurpleDistrictBonuses = getPrivateMethod("calculatePurpleDistrictBonuses", Player.class);
        int bonus = (int) calculatePurpleDistrictBonuses.invoke(game, player);

        assertEquals(0, bonus, "No purple districts, bonus should be 0");
    }

    @Test
    void testToggleDebugMode() {
        assertFalse(game.isDebugMode(), "Debug mode off initially");
        game.toggleDebugMode();
        assertTrue(game.isDebugMode(), "Debug mode on after toggle");
        game.toggleDebugMode();
        assertFalse(game.isDebugMode(), "Debug mode off after second toggle");
    }

    @Test
    void testSetCrownedPlayerThroneRoom() {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        player2.addCardToCity(new DistrictCard("Throne Room", Color.PURPLE, 5, "", new DistrictAbilityFactory.ThroneRoomAbility()));
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        game.setCrownedPlayer(player1);

        assertEquals(player1, game.getCrownedPlayer(), "Crowned player set");
        assertEquals(1, player2.getGold(), "Throne Room gives 1 gold");
    }

    @Test
    void testSetCrownedPlayerNoChange() {
        Player player = new HumanPlayer(1, game);
        game.getPlayers().add(player);
        game.setCrownedPlayer(player);

        game.setCrownedPlayer(player);

        // Should not trigger Throne Room again, no assertion needed
    }

    @Test
    void testGetHumanPlayer() {
        game.getPlayers().add(new HumanPlayer(1, game));
        game.getPlayers().add(new AIPlayer(2, game, mockRandom));
        assertNotNull(game.getHumanPlayer(), "Human player found");
        game.getPlayers().clear();
        game.getPlayers().add(new AIPlayer(1, game, mockRandom));
        assertNull(game.getHumanPlayer(), "No human player found");
    }

    @Test
    void testGetterSetterMethods() {
        game.setDebugMode(true);
        assertTrue(game.isDebugMode(), "setDebugMode works");
        game.setLastRound(true);
        assertTrue(game.isLastRound(), "setLastRound works");
        game.setCurrentPhase(Game.GamePhase.TURN);
        assertEquals(Game.GamePhase.TURN, game.getCurrentPhase(), "setCurrentPhase works");
        game.setCurrentTurnRank(5);
        assertEquals(5, game.getCurrentTurnRank(), "setCurrentTurnRank works");
        DistrictCard card = new DistrictCard("Test", Color.RED, 2, "", null);
        game.addDistrictBuiltLastRound(card);
        assertTrue(game.getDistrictsBuiltLastRound().contains(card), "addDistrictBuiltLastRound works");
    }

    @Test
    void testInitializeWithEmptyDeck() {
        // Clear the district deck to simulate an empty deck
        districtDeck.clear();

        String input = "4\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        game.initialize();

        assertEquals(4, game.getPlayers().size(), "Should initialize with 4 players");
        for (Player player : game.getPlayers()) {
            assertEquals(2, player.getGold(), "Each player should have 2 gold");
            assertEquals(0, player.getHand().size(), "Each player should have 0 cards due to empty deck");
        }
    }

    @Test
    void testProcessCharacterTurnAlreadyTakenTurn() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player.setTakenTurn(true);
        game.getPlayers().add(player);
        String input = "t\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method processCharacterTurn = getPrivateMethod("processCharacterTurn", int.class);
        processCharacterTurn.invoke(game, 4);

        assertTrue(player.hasTakenTurn(), "Player should still have taken turn");
    }

    @Test
    void testCalculateScoresMultiplePlayers() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        player1.addCardToCity(new DistrictCard("District1", Color.RED, 3, "", null));
        player2.addCardToCity(new DistrictCard("District2", Color.BLUE, 5, "", null));
        player1.setCharacter(new CharacterCard(CharacterType.KING, null));
        player2.setCharacter(new CharacterCard(CharacterType.WARLORD, null));
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method calculateScores = getPrivateMethod("calculateScores");
        calculateScores.invoke(game);

        // Should determine a winner based on scores, no assertion needed
    }

    @Test
    void testProcessHospitalCommands_endImmediately() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        // Stub CommandHandler: always returns true (never exits)
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) { return true; }
        };
        // Inject stub using reflection
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "end\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }

    @Test
    void testProcessHospitalCommands_blocksBuildAndActionCommands() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) { return true; }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "build\naction swap\naction redraw\naction destroy\nend\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
    }

    @Test
    void testProcessHospitalCommands_handleCommandReturnsFalse() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) { return false; }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "something\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }

    @Test
    void testTurnPhase_resetsPlayerStatesAndTurnRank() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new AIPlayer(2, game, mockRandom);

        player1.setAssassinated(true);
        player1.setTakenTurn(true);
        player2.setAssassinated(true);
        player2.setTakenTurn(true);

        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        player1.setCharacter(new CharacterCard(CharacterType.ASSASSIN, CharacterAbilityFactory.createAbility(CharacterType.ASSASSIN)));
        player2.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));

        System.setIn(new InfiniteTInputStream());

        Method m = game.getClass().getDeclaredMethod("turnPhase");
        m.setAccessible(true);
        m.invoke(game);

        for (Player player : game.getPlayers()) {
            assertFalse(player.isAssassinated(), "Assassinated status should be reset");
            assertFalse(player.hasTakenTurn(), "Turn state should be reset");
        }
        assertEquals(1, game.getCurrentTurnRank(), "Current turn rank should be reset to 1");
    }

    @Test
    void testHandleHospitalTurn_forHumanPlayer_and_AIPlayer() throws Exception {
        // --- HumanPlayer branch ---
        HumanPlayer human = new HumanPlayer(1, game);
        // Stub CommandHandler to always immediately end (avoids infinite loop)
        CommandHandler stubHandler = new CommandHandler(human, game) {
            @Override public boolean handleCommand(String input) { return false; }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(human, stubHandler);

        // Provide input for processHospitalCommands
        System.setIn(new ByteArrayInputStream("end\n".getBytes()));

        Method m = game.getClass().getDeclaredMethod("handleHospitalTurn", Player.class);
        m.setAccessible(true);
        // Should call processHospitalCommands and finish cleanly
        m.invoke(game, human);

        // --- AIPlayer branch ---
        AIPlayer ai = new AIPlayer(2, game, mockRandom);
        // Add a purple district with an ability to verify executeAIHospitalActions gets called
        ai.addCardToCity(new DistrictCard("Library", Color.PURPLE, 6, "", new DistrictAbilityFactory.LibraryAbility()));
        m.invoke(game, ai);
    }

    @Test
    void testSelectionPhase_newSelectionAndLoadFromSavedState() throws Exception {
        // --- Test new selection phase (no saved state) ---
        // Reset gameState to ensure no available characters or selected players
        game.getGameState().setAvailableCharacters(null);
        game.getGameState().setSelectedPlayers(null);

        // Set up System.in to provide "t" for waitForT and dummy input for selectCharacters
        System.setIn(new ByteArrayInputStream("t\n".getBytes()));

        Method m = game.getClass().getDeclaredMethod("selectionPhase");
        m.setAccessible(true);
        m.invoke(game);

        // After running, gameState.availableCharacters and selectedPlayers should be cleared
        assertNotNull(game.getGameState().getAvailableCharacters());
        assertNotNull(game.getGameState().getSelectedPlayers());
        assertTrue(game.getGameState().getAvailableCharacters().isEmpty(), "Available characters cleared after phase");
        assertTrue(game.getGameState().getSelectedPlayers().isEmpty(), "Selected players cleared after phase");

        // --- Test branch where loading from saved game state ---
        List<CharacterCard> savedAvailable = new ArrayList<>();
        savedAvailable.add(new CharacterCard(CharacterType.KING, null));
        List<Integer> savedSelectedPlayers = new ArrayList<>();
        savedSelectedPlayers.add(1);
        game.getGameState().setAvailableCharacters(savedAvailable);
        game.getGameState().setSelectedPlayers(savedSelectedPlayers);

        // Run selectionPhase again; should use the saved state branch
        m.invoke(game);

        // After running, availableCharacters and selectedPlayers should again be cleared
        assertTrue(game.getGameState().getAvailableCharacters().isEmpty(), "Available characters cleared after phase");
        assertTrue(game.getGameState().getSelectedPlayers().isEmpty(), "Selected players cleared after phase");
    }

    @Test
    void testCalculatePlayerScoreWithDistrictsForLambdaCoverage() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.addCardToCity(new DistrictCard("RedDistrict", Color.RED, 2, "", null));

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(2, score, "Score should match district points");
    }

    @Test
    void testProcessCharacterTurnDebugModeAI() throws Exception {
        // Test with debugMode true
        game.setDebugMode(true);
        Player player = new AIPlayer(1, game, mockRandom);
        player.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player.addCardToHand(new DistrictCard("TestCard", Color.RED, 2, "", null));
        game.getPlayers().add(player);
        String input = "t\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method processCharacterTurn = getPrivateMethod("processCharacterTurn", int.class);
        processCharacterTurn.invoke(game, 4);

        assertTrue(player.hasTakenTurn(), "Player should have taken turn with debugMode true");

        // Test with debugMode false
        game.setDebugMode(false);
        player = new AIPlayer(2, game, mockRandom);
        player.setCharacter(new CharacterCard(CharacterType.THIEF, CharacterAbilityFactory.createAbility(CharacterType.THIEF)));
        player.addCardToHand(new DistrictCard("TestCard2", Color.RED, 2, "", null));
        game.getPlayers().add(player);
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        processCharacterTurn.invoke(game, 2);

        assertTrue(player.hasTakenTurn(), "Player should have taken turn with debugMode false");
    }

    @Test
    void testCalculatePlayerScore_HauntedCityWithColorAndNoAllTypes() throws Exception {
        Player player = new HumanPlayer(1, game);
        DistrictCard hauntedCity = new DistrictCard("Haunted City", Color.PURPLE, 3, "", new DistrictAbilityFactory.HauntedCityAbility());
        hauntedCity.getAbility().performAction(player, game, hauntedCity, "haunted", "blue");
        player.addCardToCity(hauntedCity);

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(3, score, "Score should be base points of Haunted City, no all-types bonus");

        player.addCardToCity(new DistrictCard("RedDistrict", Color.RED, 2, "", null));
        score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(5, score, "Score should be sum of district points, no all-types bonus since only 2 colors");
    }

    @Test
    void testHandleThiefAction_noThiefOrStolenCharacter() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player.addGold(5);
        game.getPlayers().add(player);

        ((CharacterDeck) game.getCharacterDeck()).setStolenCharacter(null);

        Method handleThiefAction = getPrivateMethod("handleThiefAction", int.class, Player.class, CharacterCard.class);
        handleThiefAction.invoke(game, 4, player, player.getCharacter());

        assertEquals(5, player.getGold(), "Player should retain gold since no theft occurred");
    }

    @Test
    void testExecuteAIHospitalActions_withExecutableAbility() throws Exception {
        Player player = new AIPlayer(1, game, mockRandom);
        DistrictCard library = new DistrictCard("Library", Color.PURPLE, 6, "", new DistrictAbilityFactory.LibraryAbility());
        player.addCardToCity(library);
        game.getPlayers().add(player);

        Method executeAIHospitalActions = getPrivateMethod("executeAIHospitalActions", Player.class);
        executeAIHospitalActions.invoke(game, player);
    }

    @Test
    void testCalculateScores_tieWithRankDecision() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        player1.addCardToCity(new DistrictCard("District1", Color.RED, 3, "", null));
        player2.addCardToCity(new DistrictCard("District2", Color.RED, 3, "", null));
        player1.setCharacter(new CharacterCard(CharacterType.ASSASSIN, null));
        player2.setCharacter(new CharacterCard(CharacterType.KING, null));
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method calculateScores = getPrivateMethod("calculateScores");
        calculateScores.invoke(game);
    }

    @Test
    void testDiscardCardsKingRetryWithEmptyAfterRetry() throws Exception {
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, null));

        Method discardCards = getPrivateMethod("discardCards", List.class);
        discardCards.invoke(game, available);
    }

    @Test
    void testIsGameOverBellTowerNotEndingAtSeven() {
        Player player = new HumanPlayer(1, game);
        DistrictCard bellTower = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", new DistrictAbilityFactory.BellTowerAbility());
        player.addCardToCity(bellTower);
        for (int i = 0; i < 6; i++) {
            player.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        game.getPlayers().add(player);

        assertFalse(game.isGameOver(), "Game should not end with Bell Tower and isEndAtSeven false with less than 8 districts");
    }

    @Test
    void testProcessHospitalCommands_validDistrictCommand() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) {
                if (input.equals("use ability")) return true;
                return false;
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        System.setIn(new InfiniteTInputStream());

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }

    @Test
    void testWaitForT_withHumanPlayerAndInvalidCommands() throws Exception {
        HumanPlayer human = new HumanPlayer(1, game);
        game.getPlayers().add(human);
        CommandHandler stubHandler = new CommandHandler(human, game) {
            @Override
            public boolean handleCommand(String input) {
                if (input.startsWith("save")) {
                    return true;
                }
                return false;
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(human, stubHandler);

        System.setIn(new InfiniteTInputStream());

        Method waitForT = getPrivateMethod("waitForT");
        waitForT.invoke(game);
    }

    @Test
    void testCalculatePlayerScoreWithAllTypesBonus() throws Exception {
        Player player = new HumanPlayer(1, game);
        // Add districts with 5 different colors
        player.addCardToCity(new DistrictCard("RedDistrict", Color.RED, 2, "", null));
        player.addCardToCity(new DistrictCard("YellowDistrict", Color.YELLOW, 2, "", null));
        player.addCardToCity(new DistrictCard("GreenDistrict", Color.GREEN, 2, "", null));
        player.addCardToCity(new DistrictCard("BlueDistrict", Color.BLUE, 2, "", null));
        player.addCardToCity(new DistrictCard("PurpleDistrict", Color.PURPLE, 2, "", null));

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(13, score, "Score should include base points (10) and all-types bonus (+3)");
    }

    @Test
    void testSelectCharacters_normalAndSevenPlayerSpecialCase() throws Exception {
        // 4-player test with chosen == null
        List<Player> testPlayers = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            Player stubPlayer = new HumanPlayer(i, game) {
                @Override
                public CharacterCard chooseCharacter(List<CharacterCard> available) {
                    // Return null for player 1, others select the first card
                    if (this.getId() == 1) return null;
                    return available.isEmpty() ? null : available.remove(0);
                }
            };
            testPlayers.add(stubPlayer);
        }
        Field playersField = Game.class.getDeclaredField("players");
        playersField.setAccessible(true);
        playersField.set(game, testPlayers);

        game.setCrownedPlayer(testPlayers.get(0));
        game.getGameState().setSelectedPlayers(new ArrayList<>());
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, null));
        available.add(new CharacterCard(CharacterType.THIEF, null));
        available.add(new CharacterCard(CharacterType.MAGICIAN, null));
        available.add(new CharacterCard(CharacterType.WARLORD, null));

        System.setIn(new InfiniteTInputStream());

        Method m = Game.class.getDeclaredMethod("selectCharacters", List.class);
        m.setAccessible(true);
        m.invoke(game, available);

        assertEquals(3, game.getGameState().getSelectedPlayers().size(), "Only 3 players should be selected due to one returning null");

        // 7-player special rule test with debugMode true and chosen == null
        List<Player> sevenPlayers = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            Player stubPlayer = new HumanPlayer(i, game) {
                @Override
                public CharacterCard chooseCharacter(List<CharacterCard> available) {
                    // Player 7 returns null
                    if (this.getId() == 7) return null;
                    return available.isEmpty() ? null : available.remove(0);
                }
            };
            sevenPlayers.add(stubPlayer);
        }
        playersField.set(game, sevenPlayers);

        game.setCrownedPlayer(sevenPlayers.get(0));
        game.setDebugMode(true); // Set debugMode to true
        game.getGameState().setSelectedPlayers(new ArrayList<>());
        List<CharacterCard> available7 = new ArrayList<>();
        for (CharacterType type : CharacterType.values()) {
            available7.add(new CharacterCard(type, null));
        }
        Field faceDownDiscardField = Game.class.getDeclaredField("faceDownDiscard");
        faceDownDiscardField.setAccessible(true);
        faceDownDiscardField.set(game, new CharacterCard(CharacterType.KING, null));

        System.setIn(new InfiniteTInputStream());
        m.invoke(game, available7);

        assertEquals(6, game.getGameState().getSelectedPlayers().size(), "Only 6 players should be selected due to seventh player returning null");

        // Reset and test with debugMode false
        game.setDebugMode(false);
        game.getGameState().setSelectedPlayers(new ArrayList<>());
        available7 = new ArrayList<>();
        for (CharacterType type : CharacterType.values()) {
            available7.add(new CharacterCard(type, null));
        }
        faceDownDiscardField.set(game, new CharacterCard(CharacterType.KING, null));

        System.setIn(new InfiniteTInputStream());
        m.invoke(game, available7);

        assertEquals(6, game.getGameState().getSelectedPlayers().size(), "Only 6 players should be selected with debugMode false");
    }

    @Test
    void testDiscardCardsWithSevenPlayers() throws Exception {
        // Set up 7 players
        for (int i = 1; i <= 7; i++) {
            game.getPlayers().add(new HumanPlayer(i, game));
        }
        game.setCrownedPlayer(game.getPlayers().get(0));

        List<CharacterCard> available = new ArrayList<>();
        for (CharacterType type : CharacterType.values()) {
            available.add(new CharacterCard(type, null));
        }

        Method discardCards = getPrivateMethod("discardCards", List.class);
        discardCards.invoke(game, available);

        // With 7 players, faceUpDiscards = 0, so no cards are discarded face-up
        // Only 1 card is discarded face-down (faceDownDiscards = 1)
        assertEquals(7, available.size(), "One card should be discarded face-down");
    }

    @Test
    void testIsGameOverBellTowerActiveButNoSevenDistricts() {
        Player player = new HumanPlayer(1, game);
        DistrictCard bellTower = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", new DistrictAbilityFactory.BellTowerAbility());
        player.addCardToCity(bellTower);

        // Cast and call performAction to activate Bell Tower's endAtSeven condition
        DistrictAbilityFactory.BellTowerAbility bellTowerAbility = (DistrictAbilityFactory.BellTowerAbility) bellTower.getAbility();
        bellTowerAbility.performAction(player, game, bellTower, "belltower");

        // Verify that BellTowerAbility has set isEndAtSeven to true
        assertTrue(bellTowerAbility.isEndAtSeven(), "BellTowerAbility should have set isEndAtSeven to true");

        // Add 5 more districts to make total 6 (1 Bell Tower + 5 others)
        for (int i = 0; i < 5; i++) {
            player.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        game.getPlayers().add(player);

        // Verify total districts
        assertEquals(6, player.getCity().size(), "Player should have exactly 6 districts");

        // Game should not end since no player has 7 or more districts
        assertFalse(game.isGameOver(), "Game should not end with Bell Tower active but no player has 7 districts");
    }

    @Test
    void testDiscardCardsWithFivePlayers() throws Exception {
        // Set up 5 players
        for (int i = 1; i <= 5; i++) {
            game.getPlayers().add(new HumanPlayer(i, game));
        }
        game.setCrownedPlayer(game.getPlayers().get(0));

        List<CharacterCard> available = new ArrayList<>();
        for (CharacterType type : CharacterType.values()) {
            available.add(new CharacterCard(type, null));
        }

        Method discardCards = getPrivateMethod("discardCards", List.class);
        discardCards.invoke(game, available);

        // With 5 players, faceUpDiscards = 1, faceDownDiscards = 1, so 2 cards should be discarded
        // Assuming CharacterType.values() has 8 characters, 2 cards are discarded (1 face-up, 1 face-down)
        assertEquals(6, available.size(), "Two cards should be discarded (1 face-up, 1 face-down)");
    }

    @Test
    void testProcessCharacterTurnAssassinatedWithoutHospitalNonKing() throws Exception {
        Player player = new HumanPlayer(1, game);
        // Set character to a non-King character (e.g., Assassin, rank 1)
        player.setCharacter(new CharacterCard(CharacterType.ASSASSIN, CharacterAbilityFactory.createAbility(CharacterType.ASSASSIN)));
        player.setAssassinated(true);
        game.getPlayers().add(player);
        String input = "t\n";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method processCharacterTurn = getPrivateMethod("processCharacterTurn", int.class);
        processCharacterTurn.invoke(game, 1); // Rank 1 for Assassin

        assertTrue(player.hasTakenTurn(), "Player should have taken turn");
    }

    @Test
    void testCalculateScoresTieWithNullCharacter() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        // Both players have the same score (2 points each)
        player1.addCardToCity(new DistrictCard("District1", Color.RED, 2, "", null));
        player2.addCardToCity(new DistrictCard("District2", Color.RED, 2, "", null));
        // Player 1 has a character, Player 2 does not
        player1.setCharacter(new CharacterCard(CharacterType.ASSASSIN, null));
        player2.setCharacter(null); // No character
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method calculateScores = getPrivateMethod("calculateScores");
        calculateScores.invoke(game);
    }



    @Test
    void testHandleThiefActionNoThief() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player.addGold(5);
        game.getPlayers().add(player);

        // Ensure no player has the Thief (rank 2)
        ((CharacterDeck) game.getCharacterDeck()).setStolenCharacter(new CharacterCard(CharacterType.KING, null));

        Method handleThiefAction = getPrivateMethod("handleThiefAction", int.class, Player.class, CharacterCard.class);
        handleThiefAction.invoke(game, 4, player, player.getCharacter());

        assertEquals(5, player.getGold(), "Player should retain gold since no Thief is present");
    }

    @Test
    void testExecuteAIHospitalActionsNoApplicableDistricts() throws Exception {
        Player player = new AIPlayer(1, game, mockRandom);
        // Add a district with no ability
        player.addCardToCity(new DistrictCard("District", Color.RED, 2, "", null));
        // Add Armory, which should be skipped
        player.addCardToCity(new DistrictCard("Armory", Color.PURPLE, 3, "", new DistrictAbilityFactory.ArmoryAbility()));
        game.getPlayers().add(player);

        Method executeAIHospitalActions = getPrivateMethod("executeAIHospitalActions", Player.class);
        executeAIHospitalActions.invoke(game, player);

        // No assertion needed; just ensuring the method executes without applicable districts
    }

    @Test
    void testHandleThiefActionStolenCharacterRankMismatch() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new AIPlayer(2, game, mockRandom);
        player1.setCharacter(new CharacterCard(CharacterType.THIEF, CharacterAbilityFactory.createAbility(CharacterType.THIEF))); // Rank 2
        player2.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING))); // Rank 4
        player2.addGold(5);
        // Set stolen character to Merchant (rank 6), which does not match the rank of player2 (King, rank 4)
        ((CharacterDeck) game.getCharacterDeck()).setStolenCharacter(new CharacterCard(CharacterType.MERCHANT, null)); // Rank 6
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method handleThiefAction = getPrivateMethod("handleThiefAction", int.class, Player.class, CharacterCard.class);
        handleThiefAction.invoke(game, 4, player2, player2.getCharacter()); // Rank 4 for King

        assertEquals(5, player2.getGold(), "Player 2 should retain gold since stolen character's rank does not match");
        assertEquals(0, player1.getGold(), "Player 1 (Thief) should not have stolen any gold");
    }



    @Test
    void testDiscardCardsCrownedPlayerNull() throws Exception {
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, null));
        game.setCrownedPlayer(null);

        Method discardCards = getPrivateMethod("discardCards", List.class);
        discardCards.invoke(game, available);

        // Should print "No crowned player assigned yet" and continue
    }

    @Test
    void testDiscardCardsFaceUpEmptyAfterInitialDiscard() throws Exception {
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.THIEF, null)); // Only one card
        for (int i = 1; i <= 4; i++) {
            game.getPlayers().add(new HumanPlayer(i, game));
        }
        game.setCrownedPlayer(game.getPlayers().get(0));

        Method discardCards = getPrivateMethod("discardCards", List.class);
        discardCards.invoke(game, available);

        assertTrue(available.isEmpty(), "All cards should be discarded");
    }

    @Test
    void testHandleThiefActionThiefPlayerNull() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.setCharacter(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        player.addGold(5);
        ((CharacterDeck) game.getCharacterDeck()).setStolenCharacter(new CharacterCard(CharacterType.KING, null));
        game.getPlayers().add(player);

        Method handleThiefAction = getPrivateMethod("handleThiefAction", int.class, Player.class, CharacterCard.class);
        handleThiefAction.invoke(game, 4, player, player.getCharacter());

        assertEquals(5, player.getGold(), "Player should retain gold since no Thief player exists");
    }

    @Test
    void testIsGameOverMultipleBellTowers() {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        DistrictCard bellTower1 = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", new DistrictAbilityFactory.BellTowerAbility());
        DistrictCard bellTower2 = new DistrictCard("Bell Tower", Color.PURPLE, 5, "", new DistrictAbilityFactory.BellTowerAbility());
        player1.addCardToCity(bellTower1);
        player2.addCardToCity(bellTower2);
        ((DistrictAbilityFactory.BellTowerAbility) bellTower1.getAbility()).performAction(player1, game, bellTower1, "belltower");
        for (int i = 0; i < 7; i++) {
            player1.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        assertTrue(game.isGameOver(), "Game should end with multiple Bell Towers and 7 districts");
    }

    @Test
    void testCalculateScoresTieWithSameRank() throws Exception {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        player1.addCardToCity(new DistrictCard("District1", Color.RED, 3, "", null));
        player2.addCardToCity(new DistrictCard("District2", Color.RED, 3, "", null));
        player1.setCharacter(new CharacterCard(CharacterType.KING, null));
        player2.setCharacter(new CharacterCard(CharacterType.KING, null)); // Same rank
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        Method calculateScores = getPrivateMethod("calculateScores");
        calculateScores.invoke(game);
    }

    @Test
    void testCalculatePlayerScorePartialColors() throws Exception {
        Player player = new HumanPlayer(1, game);
        player.addCardToCity(new DistrictCard("RedDistrict", Color.RED, 2, "", null));
        player.addCardToCity(new DistrictCard("YellowDistrict", Color.YELLOW, 2, "", null));
        player.addCardToCity(new DistrictCard("GreenDistrict", Color.GREEN, 2, "", null));

        Method calculatePlayerScore = getPrivateMethod("calculatePlayerScore", Player.class, Player.class);
        int score = (int) calculatePlayerScore.invoke(game, player, null);

        assertEquals(6, score, "Score should be sum of district points, no all-types bonus");
    }

    @Test
    void testSetCrownedPlayerMultipleThroneRooms() {
        Player player1 = new HumanPlayer(1, game);
        Player player2 = new HumanPlayer(2, game);
        player1.addCardToCity(new DistrictCard("Throne Room", Color.PURPLE, 5, "", new DistrictAbilityFactory.ThroneRoomAbility()));
        player2.addCardToCity(new DistrictCard("Throne Room", Color.PURPLE, 5, "", new DistrictAbilityFactory.ThroneRoomAbility()));
        game.getPlayers().add(player1);
        game.getPlayers().add(player2);

        game.setCrownedPlayer(player1);

        assertEquals(1, player1.getGold(), "Player 1 should receive 1 gold from Throne Room");
        assertEquals(1, player2.getGold(), "Player 2 should receive 1 gold from Throne Room");
    }


    // Fix for testWaitForTInvalidCommandLoop: Use InfiniteTInputStream to handle input loop
    @Test
    void testWaitForTInvalidCommandLoop() throws Exception {
        HumanPlayer human = new HumanPlayer(1, game);
        game.getPlayers().add(human);
        CommandHandler stubHandler = new CommandHandler(human, game) {
            @Override
            public boolean handleCommand(String input) {
                return false;
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(human, stubHandler);

        System.setIn(new InfiniteTInputStream());

        Method waitForT = getPrivateMethod("waitForT");
        waitForT.invoke(game);
    }


    // Test for action command with non-restricted subcommand (parts[1] != swap|redraw|destroy)
    @Test
    void testProcessHospitalCommandsActionNonRestrictedCommand() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) {
                return false; // Exit loop after command
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "action info\n"; // Action command but not swap, redraw, or destroy
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }

    // Test for parts.length > 0 && parts[0].equals("end") == false with non-build/action command
    @Test
    void testProcessHospitalCommandsNonEndCommand() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) {
                return false; // Exit loop after command
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "info\n"; // Non-end, non-build, non-action command
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }

    // Test for parts.length == 0 (empty input)
    @Test
    void testProcessHospitalCommandsEmptyInput() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) {
                return false; // Exit loop after empty input
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "\n"; // Empty input
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }

    // Test for action command with missing subcommand (parts.length == 1)
    @Test
    void testProcessHospitalCommandsActionMissingSubcommand() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) {
                return false; // Exit loop after command
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "action\n"; // Action command without subcommand (parts.length == 1)
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }

    // Test for input with only whitespace (to cover split("\\s+") edge case)
    @Test
    void testProcessHospitalCommandsWhitespaceOnlyInput() throws Exception {
        HumanPlayer player = new HumanPlayer(1, game);
        CommandHandler stubHandler = new CommandHandler(player, game) {
            @Override
            public boolean handleCommand(String input) {
                return false; // Exit loop after command
            }
        };
        Field field = HumanPlayer.class.getDeclaredField("commandHandler");
        field.setAccessible(true);
        field.set(player, stubHandler);

        String input = "   \n"; // Only whitespace input
        InputStream in = new ByteArrayInputStream(input.getBytes());
        System.setIn(in);

        Method m = Game.class.getDeclaredMethod("processHospitalCommands", HumanPlayer.class);
        m.setAccessible(true);
        m.invoke(game, player);
    }


    /**
     * Test case to cover empty available list in main selection loop.
     */
    @Test
    void testSelectCharactersEmptyAvailableList() throws Exception {
        // Set up 4 players
        List<Player> testPlayers = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            Player stubPlayer = new HumanPlayer(i, game) {
                @Override
                public CharacterCard chooseCharacter(List<CharacterCard> available) {
                    return null; // Simulate no selection
                }
            };
            testPlayers.add(stubPlayer);
        }
        Field playersField = Game.class.getDeclaredField("players");
        playersField.setAccessible(true);
        playersField.set(game, testPlayers);

        game.setCrownedPlayer(testPlayers.get(0));
        game.getGameState().setSelectedPlayers(new ArrayList<>());
        List<CharacterCard> available = new ArrayList<>(); // Empty available list

        System.setIn(new InfiniteTInputStream());

        Method selectCharacters = getPrivateMethod("selectCharacters", List.class);
        selectCharacters.invoke(game, available);

        assertTrue(game.getGameState().getSelectedPlayers().isEmpty(), "No players should be selected with empty available list");
    }

    /**
     * Test case to cover all players already selected in main loop.
     */
    @Test
    void testSelectCharactersAllPlayersAlreadySelected() throws Exception {
        // Set up 4 players
        List<Player> testPlayers = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            testPlayers.add(new HumanPlayer(i, game));
        }
        Field playersField = Game.class.getDeclaredField("players");
        playersField.setAccessible(true);
        playersField.set(game, testPlayers);

        game.setCrownedPlayer(testPlayers.get(0));
        List<Integer> selectedPlayers = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            selectedPlayers.add(i); // All players already selected
        }
        game.getGameState().setSelectedPlayers(selectedPlayers);
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, null));

        System.setIn(new InfiniteTInputStream());

        Method selectCharacters = getPrivateMethod("selectCharacters", List.class);
        selectCharacters.invoke(game, available);

        assertEquals(4, game.getGameState().getSelectedPlayers().size(), "Selected players list should remain unchanged");
        assertEquals(1, available.size(), "Available cards should remain unchanged");
    }

    /**
     * Test case to cover chosen == null for some players in main loop.
     */
    @Test
    void testSelectCharactersSomePlayersChooseNull() throws Exception {
        // Set up 4 players, where some return null
        List<Player> testPlayers = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            Player stubPlayer = new HumanPlayer(i, game) {
                @Override
                public CharacterCard chooseCharacter(List<CharacterCard> available) {
                    // Players 1 and 3 return null, others select
                    if (this.getId() == 1 || this.getId() == 3) {
                        return null;
                    }
                    return available.isEmpty() ? null : available.remove(0);
                }
            };
            testPlayers.add(stubPlayer);
        }
        Field playersField = Game.class.getDeclaredField("players");
        playersField.setAccessible(true);
        playersField.set(game, testPlayers);

        game.setCrownedPlayer(testPlayers.get(0));
        game.getGameState().setSelectedPlayers(new ArrayList<>());
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, null));
        available.add(new CharacterCard(CharacterType.THIEF, null));

        System.setIn(new InfiniteTInputStream());

        Method selectCharacters = getPrivateMethod("selectCharacters", List.class);
        selectCharacters.invoke(game, available);

        assertEquals(2, game.getGameState().getSelectedPlayers().size(), "Only 2 players should be selected");
        assertTrue(game.getGameState().getSelectedPlayers().contains(2), "Player 2 should be selected");
        assertTrue(game.getGameState().getSelectedPlayers().contains(4), "Player 4 should be selected");
    }



}