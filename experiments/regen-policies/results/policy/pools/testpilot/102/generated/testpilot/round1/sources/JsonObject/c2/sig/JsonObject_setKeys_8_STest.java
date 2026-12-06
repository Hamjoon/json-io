package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setKeys_8_STest {

    @Test
    public void testSetKeys() {
        // Arrange: create a JsonObject and a keys array
        JsonObject jsonObject = new JsonObject();
        Object[] keys = new Object[] { "first", "second", "third" };

        // Act: set the keys on the JsonObject
        jsonObject.setKeys(keys);

        // Assert: getKeys should return the same array instance (reference equality)
        // and the contents should be equal to the original array.
        Object[] returnedKeys = jsonObject.getKeys();

        // The returned array should be the exact same object that was passed in.
        assertSame("JsonObject should store the exact keys array reference", keys, returnedKeys);

        // The contents of the returned array should match the original values.
        assertArrayEquals("The keys stored in JsonObject should match the supplied keys", keys, returnedKeys);

        // Additionally, verify that modifying the original array after setKeys
        // is reflected in the JsonObject (since setKeys stores the reference).
        keys[0] = "modified";
        assertEquals("Modification of the original array should be visible through JsonObject",
                "modified", jsonObject.getKeys()[0]);
    }
}
