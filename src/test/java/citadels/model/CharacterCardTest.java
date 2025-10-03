package citadels.model;

import citadels.abilities.CharacterAbilityFactory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the CharacterCard class, covering creation and color association.
 */
public class CharacterCardTest {

    @Test
    void testCharacterCardCreation() {
        // Test creating a character card
        CharacterCard card = new CharacterCard(CharacterType.KING, CharacterAbilityFactory.createAbility(CharacterType.KING));
        assertEquals(CharacterType.KING, card.getType(), "Character type should be KING");
        assertEquals(4, card.getRank(), "King rank should be 4");
        assertEquals("King", card.getName(), "Character name should be King");
        assertTrue(card.getAbility() instanceof CharacterAbilityFactory.KingAbility,
                "King should have KingAbility");
    }

    @Test
    void testGetCharacterColor() {
        // Test character color association
        CharacterCard kingCard = new CharacterCard(CharacterType.KING, null);
        assertEquals(Color.YELLOW, kingCard.getCharacterColor(), "King should be associated with YELLOW");

        CharacterCard assassinCard = new CharacterCard(CharacterType.ASSASSIN, null);
        assertNull(assassinCard.getCharacterColor(), "Assassin should have no color");

        CharacterCard warlordCard = new CharacterCard(CharacterType.WARLORD, null);
        assertEquals(Color.RED, warlordCard.getCharacterColor(), "Warlord should be associated with RED");
    }
}