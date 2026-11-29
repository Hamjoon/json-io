package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonString;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() {
        // JsonValue is abstract, so we use a concrete subclass (JsonString) that
        // forwards the line/column information to the base class.
        JsonValue jsonValue = new JsonString("sample", 3, 17);

        // Verify that getCol() returns the column that was supplied to the constructor.
        assertEquals("The column number should be the one provided to the constructor", 17, jsonValue.getCol());
    }
}
