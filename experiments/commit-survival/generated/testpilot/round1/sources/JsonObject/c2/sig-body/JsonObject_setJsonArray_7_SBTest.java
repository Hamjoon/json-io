package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonObject_setJsonArray_7_SBTest {

    @Test
    public void testSetJsonArray() {
        // Arrange: create a JsonObject and a sample array
        JsonObject jsonObject = new JsonObject();
        Object[] sampleArray = new Object[] { "alpha", 42, Boolean.TRUE };

        // Act: set the array into the JsonObject
        jsonObject.setJsonArray(sampleArray);

        // Assert: the JsonObject should now contain a single entry with key "items"
        assertTrue("JsonObject should contain the key 'items'", jsonObject.containsKey("items"));
        assertEquals("JsonObject should contain exactly one entry", 1, jsonObject.size());

        // The value stored under "items" must be the same array instance that was supplied
        Object stored = jsonObject.get("items");
        assertSame("Stored array should be the same instance passed to setJsonArray", sampleArray, stored);

        // The contents of the stored array must match the original array
        assertArrayEquals("Stored array contents should match the original array", sampleArray, (Object[]) stored);
    }
}
