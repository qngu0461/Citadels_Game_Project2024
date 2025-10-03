package citadels.model;

import citadels.abilities.DistrictAbilityFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the DistrictCard class, covering creation, points calculation, and equality.
 */
public class DistrictCardTest {

    @Test
    void testDistrictCardCreation() {
        // Test creating a regular district card
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        assertEquals("Tavern", card.getName(), "Name should be Tavern");
        assertEquals(Color.GREEN, card.getColor(), "Color should be GREEN");
        assertEquals(1, card.getCost(), "Cost should be 1");
        assertEquals(1, card.getPoints(), "Points should equal cost (1)");
        assertEquals("", card.getText(), "Text should be empty");
        assertNull(card.getAbility(), "Ability should be null for non-purple card");
    }

    @Test
    void testSpecialPointsForDragonGate() {
        // Test special points for Dragon Gate
        DistrictCard dragonGate = new DistrictCard("Dragon Gate", Color.PURPLE, 6, "", null);
        assertEquals(8, dragonGate.getPoints(), "Dragon Gate should be worth 8 points");
    }

    @Test
    void testSpecialPointsForUniversity() {
        // Test special points for University
        DistrictCard university = new DistrictCard("University", Color.PURPLE, 6, "", null);
        assertEquals(8, university.getPoints(), "University should be worth 8 points");
    }

    @Test
    void testPurpleCardWithAbility() {
        // Test purple card with ability
        DistrictCard lab = new DistrictCard("Laboratory", Color.PURPLE, 5,
                "Discard 1 card to receive 1 gold.", DistrictAbilityFactory.createAbility("Laboratory"));
        assertEquals("Laboratory", lab.getName(), "Name should be Laboratory");
        assertEquals(Color.PURPLE, lab.getColor(), "Color should be PURPLE");
        assertEquals(5, lab.getCost(), "Cost should be 5");
        assertEquals(5, lab.getPoints(), "Points should equal cost (5)");
        assertEquals("Discard 1 card to receive 1 gold.", lab.getText(), "Text should be correct");
        assertTrue(lab.getAbility() instanceof DistrictAbilityFactory.LaboratoryAbility,
                "Should have LaboratoryAbility");
    }

    @Test
    void testEquals() {
        // Test equality based on name
        DistrictCard card1 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card2 = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        DistrictCard card3 = new DistrictCard("Temple", Color.BLUE, 2, "", null);

        assertTrue(card1.equals(card2), "Cards with same name should be equal");
        assertFalse(card1.equals(card3), "Cards with different names should not be equal");
    }

    @Test
    void testToString() {
        // Test toString format
        DistrictCard card = new DistrictCard("Tavern", Color.GREEN, 1, "", null);
        assertEquals("Tavern [green1]", card.toString(), "toString should return correct format");
    }
}