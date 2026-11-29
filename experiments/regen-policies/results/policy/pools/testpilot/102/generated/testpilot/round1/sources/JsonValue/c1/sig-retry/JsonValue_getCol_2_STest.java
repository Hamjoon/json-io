package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValueChar;
import com.cedarsoftware.io.JsonValueString;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonValue#getCol()}.
 */
public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() {
        // JsonValue created with a character token
        JsonValue charToken = new JsonValueChar(1, 15, 'x');
        assertEquals("Column should match the value passed to the constructor (char token).",
                15, charToken.getCol());

        // JsonValue created with a string token
        JsonValue stringToken = new JsonValueString(2, 8, "sample");
        assertEquals("Column should match the value passed to the constructor (string token).",
                8, stringToken.getCol());
    }
}
