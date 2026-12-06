package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() {
        // Arrange: create a JsonValue with a known column number.
        // JsonValue is abstract, so we instantiate an anonymous concrete subclass.
        final int expectedCol = 13;
        JsonValue jsonValue = new JsonValue("sample", 2, expectedCol) {
            @Override
            public Object getValue() {
                // Simple implementation sufficient for the test.
                return "sample";
            }
        };

        // Act: retrieve the column via the getter.
        int actualCol = jsonValue.getCol();

        // Assert: the getter should return the column supplied to the constructor.
        assertEquals("Column should match the value provided to constructor", expectedCol, actualCol);
    }
}
