package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonString;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() {
        // Arrange: create a concrete JsonValue (JsonString) with a known line number
        int expectedLine = 123;
        JsonString jsonValue = new JsonString("sample", expectedLine, 0);

        // Act: retrieve the line number
        int actualLine = jsonValue.getLine();

        // Assert: the retrieved line number matches the one supplied at construction
        assertEquals("JsonValue#getLine() should return the line number supplied to the constructor",
                     expectedLine, actualLine);
    }
}
