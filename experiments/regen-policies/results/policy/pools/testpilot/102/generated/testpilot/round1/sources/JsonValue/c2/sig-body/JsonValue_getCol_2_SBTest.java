package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() {
        // Arrange: create a JsonValue with a known column number.
        // The JsonValue constructor used by json‑io is (Object value, int line, int col).
        // We pass a dummy value and explicit line/col numbers.
        JsonValue jsonValue = new JsonValue("dummy", 7, 123);

        // Act: retrieve the column number via the getter.
        int col = jsonValue.getCol();

        // Assert: the column returned must match the one supplied to the constructor.
        assertEquals("The column number should be the one provided at construction time.", 123, col);
    }
}
