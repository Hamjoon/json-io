package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonString;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() {
        // Arrange: create a concrete JsonValue (JsonString) with a known line number.
        int expectedLine = 42;
        JsonValue jsonValue = new JsonString(expectedLine, 0, "sample");

        // Act: retrieve the line number via the getter.
        int actualLine = jsonValue.getLine();

        // Assert: the returned line number matches the one supplied to the constructor.
        assertEquals("JsonValue#getLine() should return the line number supplied at construction",
                     expectedLine, actualLine);
    }
}
