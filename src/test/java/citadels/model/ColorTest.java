package citadels.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ColorTest {
    @Test
    void testFromString() {
        assertEquals(Color.RED, Color.fromString("red"));
        assertEquals(Color.YELLOW, Color.fromString("yellow"));
        assertThrows(IllegalArgumentException.class, () -> Color.fromString("invalid"));
    }

    @Test
    void testToString() {
        assertEquals("red", Color.RED.toString());
        assertEquals("yellow", Color.YELLOW.toString());
    }
}