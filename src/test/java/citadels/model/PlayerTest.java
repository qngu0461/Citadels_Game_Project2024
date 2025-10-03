package citadels.model;

import citadels.abilities.CharacterAbilityFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for the Player class, covering all methods to achieve 100% code coverage.
 */
public class PlayerTest {
    private Game game;
    private Player humanPlayer;
    private Player aiPlayer;
    private DistrictDeck districtDeck;
    private CharacterDeck characterDeck;

    @BeforeEach
    void setUp() {
        districtDeck = new DistrictDeck();
        characterDeck = new CharacterDeck();
        game = mock(Game.class);
        humanPlayer = new HumanPlayer(1, game);
        aiPlayer = new AIPlayer(2, game, new Random(123L));
        game.getPlayers().add(humanPlayer);
        game.getPlayers().add(aiPlayer);
    }


    @Test
    void testBuildDistrictSuccessfully() {
        // Test building a district with sufficient gold
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(5);
        when(game.isDebugMode()).thenReturn(false);
        when(game.isLastRound()).thenReturn(false);

        assertTrue(humanPlayer.buildDistrict(1), "Building should succeed");
        assertEquals(1, humanPlayer.getCity().size(), "City should have 1 district");
        assertEquals(0, humanPlayer.getHand().size(), "Hand should be empty");
        assertEquals(4, humanPlayer.getGold(), "Gold should decrease by 1");
        assertEquals(1, humanPlayer.getDistrictsBuiltThisTurn(), "Districts built should increase");
    }

    @Test
    void testBuildDistrictInvalidIndex() {
        // Test building with an invalid index
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(5);

        assertFalse(humanPlayer.buildDistrict(0), "Building should fail due to invalid index (0)");
        assertFalse(humanPlayer.buildDistrict(2), "Building should fail due to invalid index (2)");
        assertEquals(0, humanPlayer.getCity().size(), "City should remain empty");
        assertEquals(1, humanPlayer.getHand().size(), "Hand should remain unchanged");
    }

    @Test
    void testBuildDistrictExceedsBuildLimit() {
        // Test building when build limit is exceeded
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(5);
        humanPlayer.setBuildLimit(1);
        humanPlayer.setDistrictsBuiltThisTurn(1);

        assertFalse(humanPlayer.buildDistrict(1), "Building should fail due to build limit");
        assertEquals(0, humanPlayer.getCity().size(), "City should remain empty");
        assertEquals(1, humanPlayer.getHand().size(), "Hand should remain unchanged");
    }

    @Test
    void testBuildDistrictDuplicateWithoutQuarry() {
        // Test building a duplicate district without Quarry
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToCity(card);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(5);

        assertFalse(humanPlayer.buildDistrict(1), "Building duplicate district should fail without Quarry");
        assertEquals(1, humanPlayer.getCity().size(), "City should remain unchanged");
        assertEquals(1, humanPlayer.getHand().size(), "Hand should remain unchanged");
    }

    @Test
    void testBuildDistrictDuplicateWithQuarry() {
        // Test building a duplicate district with Quarry
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard quarry = new DistrictCard("Quarry", Color.PURPLE, 5, "", null);
        humanPlayer.addCardToCity(quarry);
        humanPlayer.addCardToCity(card);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(5);

        assertTrue(humanPlayer.buildDistrict(1), "Building duplicate district should succeed with Quarry");
        assertEquals(3, humanPlayer.getCity().size(), "City should have 3 districts (including Quarry)");
        assertEquals(0, humanPlayer.getHand().size(), "Hand should be empty");
    }

    @Test
    void testBuildDistrictCostReductionWithFactory() {
        // Test building a purple district with Factory (cost reduction)
        DistrictCard factory = new DistrictCard("Factory", Color.PURPLE, 3, "", null);
        DistrictCard card = new DistrictCard("Laboratory", Color.PURPLE, 5, "", null);
        humanPlayer.addCardToCity(factory);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(4); // Cost should be reduced to 4

        assertTrue(humanPlayer.buildDistrict(1), "Building should succeed with cost reduction (Factory)");
        assertEquals(2, humanPlayer.getCity().size(), "City should have 2 districts");
        assertEquals(0, humanPlayer.getGold(), "Gold should decrease by 4");
    }

    @Test
    void testBuildDistrictCostReductionWithFactoryMinimumCost() {
        // Test building a purple district with Factory (minimum cost of 1)
        DistrictCard factory = new DistrictCard("Factory", Color.PURPLE, 3, "", null);
        DistrictCard card = new DistrictCard("Laboratory", Color.PURPLE, 1, "", null);
        humanPlayer.addCardToCity(factory);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(1); // Cost should be 1 (minimum)

        assertTrue(humanPlayer.buildDistrict(1), "Building should succeed with minimum cost (Factory)");
        assertEquals(2, humanPlayer.getCity().size(), "City should have 2 districts");
        assertEquals(0, humanPlayer.getGold(), "Gold should decrease by 1");
    }

    @Test
    void testBuildDistrictNotEnoughGold() {
        // Test building a district with insufficient gold
        DistrictCard card = new DistrictCard("Palace", Color.YELLOW, 5, "", null);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(2);

        assertFalse(humanPlayer.buildDistrict(1), "Building should fail due to insufficient gold");
        assertEquals(0, humanPlayer.getCity().size(), "City should be empty");
        assertEquals(1, humanPlayer.getHand().size(), "Hand should still have the card");
        assertEquals(2, humanPlayer.getGold(), "Gold should remain unchanged");
    }

    @Test
    void testBuildDistrictCitySizeLimit() {
        // Test building when city size limit is reached (8 districts)
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        List<DistrictCard> cityCards = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            cityCards.add(new DistrictCard("District" + i, Color.GREEN, 1, "", null));
        }
        humanPlayer.addCardsToCity(cityCards);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(5);

        assertFalse(humanPlayer.buildDistrict(1), "Building should fail due to city size limit");
        assertEquals(8, humanPlayer.getCity().size(), "City should remain at 8 districts");
        assertEquals(1, humanPlayer.getHand().size(), "Hand should remain unchanged");
    }

    @Test
    void testBuildDistrictDebugModeAndLastRound() {
        // Test building with debug mode and last round
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToHand(card);
        humanPlayer.addGold(5);
        when(game.isDebugMode()).thenReturn(true);
        when(game.isLastRound()).thenReturn(true);

        assertTrue(humanPlayer.buildDistrict(1), "Building should succeed");
        verify(game, times(1)).addDistrictBuiltLastRound(card);
    }

    @Test
    void testSetAssassinatedAndIsAssassinated() {
        humanPlayer.setAssassinated(true);
        assertTrue(humanPlayer.isAssassinated(), "Assassinated state should be true");
        humanPlayer.setAssassinated(false);
        assertFalse(humanPlayer.isAssassinated(), "Assassinated state should be false");
    }

    @Test
    void testResetTurnState() {
        humanPlayer.setDistrictsBuiltThisTurn(2);
        humanPlayer.setBuildLimit(3);
        humanPlayer.setPerformedSpecialAction(true);
        humanPlayer.setTakenTurn(true);

        humanPlayer.resetTurnState();

        assertEquals(0, humanPlayer.getDistrictsBuiltThisTurn(), "Districts built should be reset");
        assertEquals(1, humanPlayer.getBuildLimit(), "Build limit should be reset to 1");
        assertFalse(humanPlayer.hasPerformedSpecialAction(), "Special action state should be reset");
        assertFalse(humanPlayer.hasTakenTurn(), "Taken turn state should be reset");
    }

    @Test
    void testGetId() {
        assertEquals(1, humanPlayer.getId(), "Player ID should be 1");
    }

    @Test
    void testGetHand() {
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToHand(card);
        List<DistrictCard> hand = humanPlayer.getHand();
        assertEquals(1, hand.size(), "Hand should have 1 card");
        assertEquals("Tavern", hand.get(0).getName(), "Hand should contain the added card");
        assertNotSame(humanPlayer.getHand(), hand, "Should return a new list instance");
    }

    @Test
    void testGetCity() {
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToCity(card);
        List<DistrictCard> city = humanPlayer.getCity();
        assertEquals(1, city.size(), "City should have 1 district");
        assertEquals("Tavern", city.get(0).getName(), "City should contain the added district");
        assertNotSame(humanPlayer.getCity(), city, "Should return a new list instance");
    }

    @Test
    void testAddCardToCity() {
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToCity(card);
        assertEquals(1, humanPlayer.getCity().size(), "City should have 1 district");
        assertEquals("Tavern", humanPlayer.getCity().get(0).getName(), "City should contain the added district");
    }

    @Test
    void testClearCity() {
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToCity(card);
        humanPlayer.clearCity();
        assertTrue(humanPlayer.getCity().isEmpty(), "City should be empty after clearing");
    }

    @Test
    void testGetGold() {
        humanPlayer.addGold(10);
        assertEquals(10, humanPlayer.getGold(), "Gold should be 10");
    }

    @Test
    void testGetCharacterAndSetCharacter() {
        CharacterCard character = new CharacterCard(CharacterType.KING, null);
        humanPlayer.setCharacter(character);
        assertEquals(character, humanPlayer.getCharacter(), "Character should be set correctly");
    }

    @Test
    void testAddGold() {
        humanPlayer.addGold(5);
        assertEquals(5, humanPlayer.getGold(), "Gold should increase by 5");
        humanPlayer.addGold(-10);
        assertEquals(0, humanPlayer.getGold(), "Gold should not go below 0");
    }

    @Test
    void testAddCardToHand() {
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToHand(card);
        assertEquals(1, humanPlayer.getHand().size(), "Hand should have 1 card");
        assertEquals("Tavern", humanPlayer.getHand().get(0).getName(), "Hand should contain the added card");
    }

    @Test
    void testSetBuildLimitAndGetBuildLimit() {
        humanPlayer.setBuildLimit(3);
        assertEquals(3, humanPlayer.getBuildLimit(), "Build limit should be 3");
    }

    @Test
    void testGetDistrictsBuiltThisTurnAndSetDistrictsBuiltThisTurn() {
        humanPlayer.setDistrictsBuiltThisTurn(2);
        assertEquals(2, humanPlayer.getDistrictsBuiltThisTurn(), "Districts built should be 2");
    }

    @Test
    void testClearHand() {
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToHand(card);
        humanPlayer.clearHand();
        assertTrue(humanPlayer.getHand().isEmpty(), "Hand should be empty after clearing");
    }

    @Test
    void testAddCardsToHand() {
        List<DistrictCard> cards = new ArrayList<>();
        cards.add(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        cards.add(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        humanPlayer.addCardsToHand(cards);
        assertEquals(2, humanPlayer.getHand().size(), "Hand should have 2 cards");
    }

    @Test
    void testRemoveDistrictFromCity() {
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        humanPlayer.addCardToCity(card);
        humanPlayer.removeDistrictFromCity(card);
        assertTrue(humanPlayer.getCity().isEmpty(), "City should be empty after removing district");
    }

    @Test
    void testAddCardsToCity() {
        List<DistrictCard> cards = new ArrayList<>();
        cards.add(new DistrictCard("Tavern", Color.GREEN, 1, "", null));
        cards.add(new DistrictCard("Temple", Color.BLUE, 2, "", null));
        humanPlayer.addCardsToCity(cards);
        assertEquals(2, humanPlayer.getCity().size(), "City should have 2 districts");
    }

    @Test
    void testHasPerformedSpecialActionAndSetPerformedSpecialAction() {
        humanPlayer.setPerformedSpecialAction(true);
        assertTrue(humanPlayer.hasPerformedSpecialAction(), "Special action state should be true");
        humanPlayer.setPerformedSpecialAction(false);
        assertFalse(humanPlayer.hasPerformedSpecialAction(), "Special action state should be false");
    }

    @Test
    void testHasTakenTurnAndSetTakenTurn() {
        humanPlayer.setTakenTurn(true);
        assertTrue(humanPlayer.hasTakenTurn(), "Taken turn state should be true");
        humanPlayer.setTakenTurn(false);
        assertFalse(humanPlayer.hasTakenTurn(), "Taken turn state should be false");
    }

    @Test
    void testAIPlayerChooseCharacter() {
        // Test AI character selection logic
        List<CharacterCard> available = new ArrayList<>();
        available.add(new CharacterCard(CharacterType.ASSASSIN, CharacterAbilityFactory.createAbility(CharacterType.ASSASSIN)));
        available.add(new CharacterCard(CharacterType.ARCHITECT, CharacterAbilityFactory.createAbility(CharacterType.ARCHITECT)));

        // AI should prefer Architect if low on cards
        aiPlayer.clearHand();
        CharacterCard chosen = aiPlayer.chooseCharacter(available);
        assertEquals(CharacterType.ARCHITECT, chosen.getType(), "AI should choose Architect when low on cards");
    }
}