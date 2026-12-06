package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setJsonArray_7_SBTest {

    @Test
    public void testSetJsonArray() {
        // Arrange: create a JsonObject and a sample array
        JsonObject jsonObject = new JsonObject();
        Object[] sampleArray = new Object[] { "alpha", 42, Boolean.TRUE };

        // Act: set the array into the JsonObject
        jsonObject.setJsonArray(sampleArray);

        // Assert: the JsonObject should now return the same array instance via getJsonArray()
        Object[] stored = jsonObject.getJsonArray();
        assertSame("Stored array should be the same instance passed to setJsonArray",
                sampleArray, stored);

        // The contents of the stored array must match the original array
        assertArrayEquals("Stored array contents should match the original array",
                sampleArray, stored);
    }
}
