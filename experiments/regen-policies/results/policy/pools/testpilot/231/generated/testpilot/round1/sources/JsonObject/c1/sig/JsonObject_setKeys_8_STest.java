package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setKeys_8_STest {

    @Test
    public void testSetKeys() {
        // Arrange: create a JsonObject and a keys array with diverse element types
        JsonObject jsonObject = new JsonObject();
        Object[] keys = new Object[] { "firstKey", 42, null };

        // Act: set the keys on the JsonObject
        jsonObject.setKeys(keys);

        // Assert: the internal keys reference should be the same object that was passed in
        assertSame("JsonObject should keep a reference to the supplied keys array", keys, jsonObject.getKeys());

        // Assert: the content of the returned keys array must match the original content
        assertArrayEquals("Returned keys array should contain the same elements as the original", keys, jsonObject.getKeys());

        // Mutate the original array and verify that the JsonObject reflects the change
        // (JsonObject stores the reference, it does not copy the array)
        keys[0] = "modifiedKey";
        assertEquals("JsonObject should reflect modifications to the original array", "modifiedKey", jsonObject.getKeys()[0]);
    }
}
