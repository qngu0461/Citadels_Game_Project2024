package citadels.model;

import citadels.abilities.CharacterAbilityFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AIPlayerTest {
    private Game game;
    private AIPlayer aiPlayer;
    private DistrictDeck districtDeck;
    private CharacterDeck characterDeck;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setUp() {
        districtDeck = mock(DistrictDeck.class);
        characterDeck = mock(CharacterDeck.class);
        game = mock(Game.class);
        when(game.getDistrictDeck()).thenReturn(districtDeck);
        aiPlayer = new AIPlayer(1, game, new Random(123L));
        List<Player> players = new ArrayList<>();
        players.add(aiPlayer);
        when(game.getPlayers()).thenReturn(players);

        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        outContent.reset();
    }

    @Test
    void testChooseCharacterEmptyList() {
        List<CharacterCard> available = new ArrayList<>();
        when(game.isDebugMode()).thenReturn(true);

        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertNull(chosen, "Should return null when available list is empty");
        assertTrue(outContent.toString().contains("Debug: Player 1 has no characters to choose from."));
    }


    @Test
    void testChooseCharacterHighGoldAndCards() {
        aiPlayer.addGold(6);
        aiPlayer.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        aiPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));
        available.add(new CharacterCard(CharacterType.ARCHITECT, CharacterAbilityFactory.createAbility(CharacterType.ARCHITECT)));

        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.ARCHITECT, chosen.getType(), "AI should choose Architect when high on gold and cards");
    }

    @Test
    void testChooseCharacterWarlordThreat() {
        Player opponent = new AIPlayer(2, game, new Random(456L));
        for (int i = 0; i < 6; i++) {
            opponent.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        List<Player> players = new ArrayList<>();
        players.add(aiPlayer);
        players.add(opponent);
        when(game.getPlayers()).thenReturn(players);

        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.WARLORD, CharacterAbilityFactory.createAbility(CharacterType.WARLORD)));
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        aiPlayer.addGold(5);
        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.WARLORD, chosen.getType(), "AI should choose Warlord to counter opponent's large city");
    }

    @Test
    void testChooseCharacterAssassinThreat() {
        Player opponent = new AIPlayer(2, game, new Random(456L));
        for (int i = 0; i < 5; i++) {
            opponent.addCardToCity(new DistrictCard("District" + i, Color.RED, 2, "", null));
        }
        opponent.addGold(6);
        List<Player> players = new ArrayList<>();
        players.add(aiPlayer);
        players.add(opponent);
        when(game.getPlayers()).thenReturn(players);

        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.ASSASSIN, CharacterAbilityFactory.createAbility(CharacterType.ASSASSIN)));
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        aiPlayer.addGold(5);
        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.ASSASSIN, chosen.getType(), "AI should choose Assassin when opponent has large city or high gold");
    }


    @Test
    void testChooseCharacterThiefOpponentHighGold() {
        aiPlayer.addGold(5);
        Player opponent = new AIPlayer(2, game, new Random(456L));
        opponent.addGold(4);
        List<Player> players = new ArrayList<>();
        players.add(aiPlayer);
        players.add(opponent);
        when(game.getPlayers()).thenReturn(players);

        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.THIEF, CharacterAbilityFactory.createAbility(CharacterType.THIEF)));
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.THIEF, chosen.getType(), "AI should choose Thief when opponent has high gold");
    }

    @Test
    void testChooseCharacterBishopBlueDistricts() {
        aiPlayer.addCardToCity(new DistrictCard("Temple", Color.BLUE, 1, "", null));
        aiPlayer.addCardToCity(new DistrictCard("Monastery", Color.BLUE, 2, "", null));

        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.BISHOP, CharacterAbilityFactory.createAbility(CharacterType.BISHOP)));
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        aiPlayer.addGold(5);
        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.BISHOP, chosen.getType(), "AI should choose Bishop when it has many BLUE districts");
    }

    @Test
    void testChooseCharacterBishopWarlordThreat() {
        Player opponent = new AIPlayer(2, game, new Random(456L));
        opponent.addGold(5);
        List<Player> players = new ArrayList<>();
        players.add(aiPlayer);
        players.add(opponent);
        when(game.getPlayers()).thenReturn(players);

        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.BISHOP, CharacterAbilityFactory.createAbility(CharacterType.BISHOP)));
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        aiPlayer.addGold(5);
        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.BISHOP, chosen.getType(), "AI should choose Bishop when opponent poses a Warlord threat");
    }

    @Test
    void testChooseCharacterKingNoCrown() {
        Player opponent = new AIPlayer(2, game, new Random(456L));
        when(game.getCrownedPlayer()).thenReturn(opponent);

        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        aiPlayer.addGold(5);
        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.KING, chosen.getType(), "AI should choose King when it does not have the crown");
    }

    @Test
    void testChooseCharacterMatchingColor() {
        aiPlayer.addCardToCity(new DistrictCard("Castle", Color.YELLOW, 4, "", null));
        aiPlayer.addCardToCity(new DistrictCard("Palace", Color.YELLOW, 5, "", null));

        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        available.add(new CharacterCard(CharacterType.MERCHANT, CharacterAbilityFactory.createAbility(CharacterType.MERCHANT)));

        aiPlayer.addGold(5);
        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.KING, chosen.getType(), "AI should choose King when it has many YELLOW districts");
    }

    @Test
    void testChooseResourcesChooseGoldLowGold() throws Exception {
        aiPlayer.addGold(2);

        Method method = AIPlayer.class.getDeclaredMethod("chooseResources");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(4, aiPlayer.getGold(), "AI should choose to collect 2 gold");
        assertTrue(outContent.toString().contains("Player 1 collected 2 gold"));
    }

    @Test
    void testChooseResourcesChooseGoldLargeHand() throws Exception {
        aiPlayer.addGold(5);
        for (int i = 0; i < 4; i++) {
            aiPlayer.addCardToHand(new DistrictCard("District" + i, Color.GREEN, 1, "", null));
        }

        Method method = AIPlayer.class.getDeclaredMethod("chooseResources");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(7, aiPlayer.getGold(), "AI should choose to collect 2 gold");
        assertTrue(outContent.toString().contains("Player 1 collected 2 gold"));
    }

    @Test
    void testChooseResourcesChooseCards() throws Exception {
        aiPlayer.addGold(5);
        aiPlayer.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));

        DistrictCard card1 = new DistrictCard("Temple", Color.BLUE, 2, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 3, "", null);
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2);

        Method method = AIPlayer.class.getDeclaredMethod("chooseResources");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(2, aiPlayer.getHand().size(), "AI should choose to draw and keep 1 card");
        assertTrue(aiPlayer.getHand().contains(card1), "AI should choose the cheapest card (Temple)");
        verify(districtDeck).returnToBottom(card2);
    }

    @Test
    void testDrawAndChooseCardEmptyDeck() throws Exception {
        when(districtDeck.draw()).thenReturn(null);

        Method method = AIPlayer.class.getDeclaredMethod("drawAndChooseCard");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(0, aiPlayer.getHand().size(), "AI should not add cards when deck is empty");
    }

    @Test
    void testDrawAndChooseCardWithLibrary() throws Exception {
        DistrictCard library = new DistrictCard("Library", Color.PURPLE, 5, "", null);
        aiPlayer.addCardToCity(library);

        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 2, "", null);
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2);

        Method method = AIPlayer.class.getDeclaredMethod("drawAndChooseCard");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(2, aiPlayer.getHand().size(), "AI should keep all cards with Library");
        assertTrue(aiPlayer.getHand().contains(card1));
        assertTrue(aiPlayer.getHand().contains(card2));
    }

    @Test
    void testDrawAndChooseCardWithObservatory() throws Exception {
        DistrictCard observatory = new DistrictCard("Observatory", Color.PURPLE, 5, "", null);
        aiPlayer.addCardToCity(observatory);

        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 2, "", null);
        DistrictCard card3 = new DistrictCard("Temple", Color.BLUE, 3, "", null);
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2).thenReturn(card3);

        Method method = AIPlayer.class.getDeclaredMethod("drawAndChooseCard");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(1, aiPlayer.getHand().size(), "AI should keep 1 card");
        assertTrue(aiPlayer.getHand().contains(card1), "AI should choose the cheapest card (Tavern)");
        verify(districtDeck).returnToBottom(card2);
        verify(districtDeck).returnToBottom(card3);
    }

    @Test
    void testDrawAndChooseCardRandomSelection() throws Exception {
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 1, "", null);
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2);

        Method method = AIPlayer.class.getDeclaredMethod("drawAndChooseCard");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(1, aiPlayer.getHand().size(), "AI should keep 1 card");
        assertTrue(aiPlayer.getHand().contains(card1) || aiPlayer.getHand().contains(card2), "AI should choose one card randomly");
        verify(districtDeck, times(1)).returnToBottom(any(DistrictCard.class));
    }

    @Test
    void testBuildDistrictEnoughGold() throws Exception {
        aiPlayer.addGold(5);
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 3, "", null);
        aiPlayer.addCardToHand(card1);
        aiPlayer.addCardToHand(card2);

        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(1, aiPlayer.getCity().size(), "AI should build one district");
        assertTrue(aiPlayer.getCity().contains(card2), "AI should build the most expensive district (Market)");
        assertEquals(2, aiPlayer.getGold(), "Gold should be reduced by 3");
    }

    @Test
    void testBuildDistrictNotEnoughGold() throws Exception {
        aiPlayer.addGold(1);
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 2, "", null);
        aiPlayer.addCardToHand(card);

        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(0, aiPlayer.getCity().size(), "AI should not build when gold is insufficient");
        assertEquals(1, aiPlayer.getGold());
    }

    @Test
    void testBuildDistrictDuplicateWithoutQuarry() throws Exception {
        aiPlayer.addGold(5);
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        aiPlayer.addCardToHand(card1);
        aiPlayer.addCardToHand(card2);

        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(1, aiPlayer.getCity().size(), "AI should build only one district");
        assertTrue(aiPlayer.getCity().contains(card1));
        assertEquals(1, aiPlayer.getHand().size(), "Second duplicate card should remain in hand");
    }

    @Test
    void testBuildDistrictMultipleBuilds() throws Exception {
        aiPlayer.addGold(10);
        aiPlayer.setBuildLimit(2);
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Market", Color.GREEN, 3, "", null);
        DistrictCard card3 = new DistrictCard("Temple", Color.BLUE, 2, "", null);
        aiPlayer.addCardToHand(card1);
        aiPlayer.addCardToHand(card2);
        aiPlayer.addCardToHand(card3);

        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(2, aiPlayer.getCity().size(), "AI should build two districts");
        assertTrue(aiPlayer.getCity().contains(card2), "AI should build Market (cost 3)");
        assertTrue(aiPlayer.getCity().contains(card3), "AI should build Temple (cost 2)");
        assertEquals(1, aiPlayer.getHand().size(), "One card should remain in hand");
        assertEquals(5, aiPlayer.getGold(), "Gold should be reduced by 5 (3 + 2)");
    }

    @Test
    void testBuildDistrictWithFactory() throws Exception {
        DistrictCard factory = new DistrictCard("Factory", Color.PURPLE, 5, "", null);
        aiPlayer.addCardToCity(factory);

        aiPlayer.addGold(4);
        DistrictCard card = new DistrictCard("University", Color.PURPLE, 5, "", null);
        aiPlayer.addCardToHand(card);

        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(2, aiPlayer.getCity().size(), "AI should build the district");
        assertTrue(aiPlayer.getCity().contains(card));
        assertEquals(0, aiPlayer.getGold(), "Gold should be reduced by 4 (5 - 1 for Factory)");
    }

    @Test
    void testTakeTurnChooseGold() {
        aiPlayer.addGold(2);
        aiPlayer.takeTurn();
        assertEquals(4, aiPlayer.getGold(), "AI should choose to collect 2 gold");
    }

    @Test
    void testTakeTurnChooseCards() {
        aiPlayer.addGold(5);
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 6, "", null);
        DistrictCard card2 = new DistrictCard("Temple", Color.BLUE, 7, "", null);
        when(districtDeck.draw()).thenReturn(card1).thenReturn(card2);

        aiPlayer.takeTurn();
        assertEquals(1, aiPlayer.getHand().size(), "AI should choose to draw and keep 1 card");
        assertTrue(aiPlayer.getHand().contains(card1), "AI should choose the cheapest card (Tavern)");
        assertEquals(0, aiPlayer.getCity().size(), "AI should not build any district due to high cost");
    }

    @Test
    void testBuildDistrictDuplicateWithQuarry() throws Exception {
        aiPlayer.addGold(10);
        DistrictCard quarry = new DistrictCard("Quarry", Color.PURPLE, 3, "", null);
        aiPlayer.addCardToCity(quarry);

        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        aiPlayer.addCardToHand(card1);
        aiPlayer.addCardToHand(card2);

        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(2, aiPlayer.getCity().size(), "AI should build both duplicate districts with Quarry");
    }
    @Test
    void testBuildDistrictRespectsBuildLimit() throws Exception {
        aiPlayer.addGold(20);
        aiPlayer.setBuildLimit(1);
        aiPlayer.addCardToHand(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        aiPlayer.addCardToHand(new DistrictCard("Market", Color.GREEN, 2, "", null));
        aiPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 3, "", null));

        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);

        assertEquals(1, aiPlayer.getCity().size(), "AI should only build up to its build limit");
    }
    @Test
    void testBuildDistrictWithEmptyHand() throws Exception {
        aiPlayer.addGold(10); // Sufficient gold, but no hand
        Method method = AIPlayer.class.getDeclaredMethod("buildDistrict");
        method.setAccessible(true);
        method.invoke(aiPlayer);
        assertEquals(0, aiPlayer.getCity().size(), "AI should not build anything with empty hand");
    }
    @Test
    void testChooseCharacterDebugOutput() {
        when(game.isDebugMode()).thenReturn(true);
        aiPlayer.addCardToHand(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        aiPlayer.addCardToCity(new DistrictCard("Castle", Color.YELLOW, 4, "", null));
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING)));
        aiPlayer.addGold(5);

        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        String output = outContent.toString();
        assertTrue(output.contains("Debug: Player 1 choosing from: King"));
        assertTrue(output.contains("Debug: Player 1 state:"));
        assertTrue(output.contains("Debug: Player 1 chose character King"));
        assertEquals(CharacterType.KING, chosen.getType());
    }

}