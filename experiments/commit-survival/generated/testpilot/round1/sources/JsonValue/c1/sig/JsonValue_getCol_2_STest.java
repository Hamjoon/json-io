package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() {
        // Arrange: create a JsonValue with a known column number
        int expectedCol = 13;
        JsonValue jsonValue = new JsonValue("sample", 2, expectedCol);

        // Act: retrieve the column via the getter
        int actualCol = jsonValue.getCol();

        // Assert: the getter should return the column supplied to the constructor
        assertEquals("Column should match the value provided to constructor", expectedCol, actualCol);
    }
}
