package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() {
        // Arrange: create a JsonValue with a known column number.
        int expectedLine = 3;
        int expectedCol = 15;
        String sampleValue = "sample";

        JsonValue jsonValue = new JsonValue(expectedLine, expectedCol, sampleValue);

        // Act: retrieve the column number.
        int actualCol = jsonValue.getCol();

        // Assert: the column number matches the one supplied to the constructor.
        assertEquals("The column number returned by getCol() should match the constructor argument.", 
                     expectedCol, actualCol);
    }
}
