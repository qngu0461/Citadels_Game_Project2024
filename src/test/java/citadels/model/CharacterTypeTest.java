package citadels.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CharacterTypeTest {
    @Test
    void testCharacterType() {
        assertEquals(1, CharacterType.ASSASSIN.getRank());
        assertEquals("Assassin", CharacterType.ASSASSIN.getName());
        assertNotNull(CharacterType.ASSASSIN.getAbility());
        assertEquals(4, CharacterType.KING.getRank());
        assertEquals("King", CharacterType.KING.getName());
    }

    @Test
    void testFromName() {
        assertEquals(CharacterType.KING, CharacterType.fromName("King"));
        assertNull(CharacterType.fromName("Invalid"));
    }
}