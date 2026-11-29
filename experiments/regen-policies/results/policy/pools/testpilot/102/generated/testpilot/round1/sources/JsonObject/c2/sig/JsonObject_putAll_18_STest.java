package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#putAll(Map)}.
 */
public class JsonObject_putAll_18_STest {

    @Test
    public void testPutAll() {
        // Arrange: create a JsonObject with an initial entry
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("a", 1);               // existing entry that will be overwritten

        // Prepare a map with entries, including a key that collides with the existing one
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);                   // new entry
        source.put("a", 3);                   // should replace the previous value for "a"

        // Act: invoke putAll
        jsonObject.putAll(source);

        // Assert: the JsonObject now contains exactly the two keys with the expected values
        assertEquals("JsonObject should contain exactly two entries after putAll", 2, jsonObject.size());
        assertTrue("JsonObject should contain key 'a'", jsonObject.containsKey("a"));
        assertTrue("JsonObject should contain key 'b'", jsonObject.containsKey("b"));
        assertEquals("Value for key 'a' should be overwritten by source map", Integer.valueOf(3), jsonObject.get("a"));
        assertEquals("Value for key 'b' should be taken from source map", Integer.valueOf(2), jsonObject.get("b"));

        // Verify that later modifications to the source map do not affect the JsonObject
        source.put("c", 4);
        assertFalse("JsonObject should not reflect later changes to the source map", jsonObject.containsKey("c"));

        // Verify that passing a null map throws NullPointerException
        try {
            jsonObject.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
