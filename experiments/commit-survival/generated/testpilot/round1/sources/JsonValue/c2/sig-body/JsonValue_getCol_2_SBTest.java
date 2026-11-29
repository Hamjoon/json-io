package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() {
        // Create a JsonValue with a known column number.
        // The JsonValue constructor (Object value, int line, int col) is used here.
        JsonValue jsonValue = new JsonValue("sample", 3, 17);

        // Verify that getCol() returns the column that was supplied to the constructor.
        assertEquals("The column number should be the one provided to the constructor", 17, jsonValue.getCol());
    }
}
