package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonString;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() {
        // Arrange: create a concrete JsonValue (JsonString) with a known column number.
        // The JsonString constructor (String value, int line, int col) forwards the line/col
        // to the abstract JsonValue base class.
        JsonValue jsonValue = new JsonString("dummy", 7, 123);

        // Act: retrieve the column number via the getter.
        int col = jsonValue.getCol();

        // Assert: the column returned must match the one supplied to the constructor.
        assertEquals("The column number should be the one provided at construction time.", 123, col);
    }
}
