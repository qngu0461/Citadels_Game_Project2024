package citadels.model;

import citadels.commands.CommandHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class HumanPlayerTest {
    private Game game;
    private HumanPlayer humanPlayer;
    private DistrictDeck districtDeck;
    private CharacterDeck characterDeck;
    private GameState gameState;
    private CommandHandler commandHandler;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;
    private final java.io.InputStream originalIn = System.in;

    @BeforeEach
    void setUp() {
        districtDeck = mock(DistrictDeck.class);
        characterDeck = mock(CharacterDeck.class);
        game = mock(Game.class);
        gameState = mock(GameState.class);
        commandHandler = mock(CommandHandler.class);

        when(game.getGameState()).thenReturn(gameState);
        when(game.getDistrictDeck()).thenReturn(districtDeck);
        humanPlayer = new HumanPlayer(1, game);
        when(game.getPlayers()).thenReturn(new ArrayList<>(List.of(humanPlayer)));

        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        System.setIn(originalIn);
        outContent.reset();
    }

    @Test
    void testConstructor() {
        assertEquals(1, humanPlayer.getId());
        assertFalse(humanPlayer.isTurnEnded());
        assertNotNull(humanPlayer.getCommandHandler());
    }

    @Test
    void testGetCommandHandler() {
        assertNotNull(humanPlayer.getCommandHandler());
    }

    @Test
    void testChooseCharacterValidInput() throws Exception {
        List<CharacterCard> available = new ArrayList<>();
        CharacterCard king = new CharacterCard(CharacterType.KING, null);
        CharacterCard merchant = new CharacterCard(CharacterType.MERCHANT, null);
        available.add(king);
        available.add(merchant);

        String input = "King\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        when(gameState.isChoosingCharacter()).thenReturn(false);

        CharacterCard chosen = humanPlayer.chooseCharacter(available);
        assertEquals(CharacterType.KING, chosen.getType());
        assertEquals(1, available.size());
        assertEquals(merchant, available.get(0));
        assertEquals(king, humanPlayer.getCharacter());
        verify(gameState).setChoosingCharacter(true);
        verify(gameState).setChoosingCharacter(false);
        assertTrue(outContent.toString().contains("Choose your character. Available characters:"));
        assertTrue(outContent.toString().contains("King, Merchant"));
    }



    @Test
    void testChooseCharacterSkipDisplayMessage() throws Exception {
        List<CharacterCard> available = new ArrayList<>();
        CharacterCard king = new CharacterCard(CharacterType.KING, null);
        available.add(king);

        String input = "King\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        when(gameState.isChoosingCharacter()).thenReturn(true);

        CharacterCard chosen = humanPlayer.chooseCharacter(available);
        assertEquals(CharacterType.KING, chosen.getType());
        verify(gameState).setChoosingCharacter(true);
        verify(gameState).setChoosingCharacter(false);
        assertFalse(outContent.toString().contains("Choose your character. Available characters:"));
    }

    @Test
    void testPromptForResourceChoiceChooseGold() throws Exception {
        String input = "gold\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        Method method = HumanPlayer.class.getDeclaredMethod("promptForResourceChoice");
        method.setAccessible(true);
        method.invoke(humanPlayer);

        assertEquals(2, humanPlayer.getGold());
        assertTrue(outContent.toString().contains("Player 1 received 2 gold."));
    }

    @Test
    void testPromptForResourceChoiceChooseCardsEmptyDeck() throws Exception {
        String input = "cards\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        when(districtDeck.draw()).thenReturn(null);

        Method method = HumanPlayer.class.getDeclaredMethod("promptForResourceChoice");
        method.setAccessible(true);
        method.invoke(humanPlayer);

        assertTrue(outContent.toString().contains("No cards available to draw."));
    }


    @Test
    void testDrawAndChooseCardWithLibrary() throws Exception {
        String input = "collect card 1\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 2, "", null);
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2);

        DistrictCard library = new DistrictCard("Library", Color.PURPLE, 5, "", null);
        humanPlayer.addCardToCity(library);

        Method method = HumanPlayer.class.getDeclaredMethod("drawAndChooseCard");
        method.setAccessible(true);
        method.invoke(humanPlayer);

        assertTrue(outContent.toString().contains("Tavern [green], cost: 1"));
        assertTrue(outContent.toString().contains("Market [green], cost: 2"));
        assertTrue(humanPlayer.getHand().contains(card1));
        assertTrue(humanPlayer.getHand().contains(card2));
    }

    @Test
    void testDrawAndChooseCardWithObservatory() throws Exception {
        String input = "collect card 1\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 2, "", null);
        DistrictCard card3 = new DistrictCard("Temple", Color.BLUE, 1, "", null);
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2).thenReturn(card3);

        DistrictCard observatory = new DistrictCard("Observatory", Color.PURPLE, 5, "", null);
        humanPlayer.addCardToCity(observatory);

        Method method = HumanPlayer.class.getDeclaredMethod("drawAndChooseCard");
        method.setAccessible(true);
        method.invoke(humanPlayer);

        verify(districtDeck, times(3)).draw();
        assertTrue(outContent.toString().contains("Tavern [green], cost: 1"));
        assertTrue(outContent.toString().contains("Market [green], cost: 2"));
        assertTrue(outContent.toString().contains("Temple [blue], cost: 1"));
        assertTrue(humanPlayer.getHand().contains(card1));
        verify(districtDeck).returnToBottom(card2);
        verify(districtDeck).returnToBottom(card3);
    }

    @Test
    void testIsTurnEnded() throws Exception {
        assertFalse(humanPlayer.isTurnEnded());

        String input = "gold\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Method method1 = HumanPlayer.class.getDeclaredMethod("promptForResourceChoice");
        method1.setAccessible(true);
        method1.invoke(humanPlayer);

        input = "end\n" + "\n".repeat(100);
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        Method method2 = HumanPlayer.class.getDeclaredMethod("processCommands");
        method2.setAccessible(true);
        when(commandHandler.handleCommand("end")).thenReturn(false);
        method2.invoke(humanPlayer);

        assertTrue(humanPlayer.isTurnEnded());
    }
}