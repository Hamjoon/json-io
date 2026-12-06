package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class JsonObject_getJsonArray_6_SBTest {

    @Test
    public void testGetJsonArray() {
        // Case 1: JsonObject contains an "items" entry that is an Object[]
        JsonObject withArray = new JsonObject();
        Object[] expected = new Object[] { "alpha", 42, true };
        // JsonObject is a Map, so we can put the entry directly
        withArray.put("items", expected);

        Object[] actual = withArray.getJsonArray("items");

        // The method should return the exact same array instance
        assertSame("Returned array should be the same instance stored in the map", expected, actual);
        // And the contents should match
        assertArrayEquals("Returned array contents should match the stored array", expected, actual);

        // Case 2: JsonObject does NOT contain an "items" entry
        JsonObject withoutArray = new JsonObject();
        assertNull("When no 'items' entry is present, getJsonArray(\"items\") should return null",
                withoutArray.getJsonArray("items"));

        // Case 3: JsonObject contains an "items" entry that is NOT an Object[]
        JsonObject wrongType = new JsonObject();
        wrongType.put("items", "not an array");
        try {
            wrongType.getJsonArray("items");
            fail("Expected a ClassCastException when 'items' is not an Object[]");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
