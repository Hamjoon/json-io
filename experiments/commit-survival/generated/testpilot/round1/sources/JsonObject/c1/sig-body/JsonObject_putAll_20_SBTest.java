package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#putAll(Map)}.
 */
public class JsonObject_putAll_20_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a JsonObject and a source map with some entries
        JsonObject jsonObject = new JsonObject();
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        // Act: put all entries from the source map into the JsonObject
        jsonObject.putAll(source);

        // Assert: JsonObject now contains the same entries
        assertEquals("JsonObject should contain exactly the entries from the source map",
                     source.size(), jsonObject.size());
        assertEquals(Integer.valueOf(1), jsonObject.get("one"));
        assertEquals(Integer.valueOf(2), jsonObject.get("two"));
        assertTrue(jsonObject.containsKey("one"));
        assertTrue(jsonObject.containsKey("two"));

        // Modify the original map after the putAll call
        source.put("three", 3);

        // JsonObject must not reflect the later change (it should have made a copy)
        assertFalse("JsonObject must not be affected by later changes to the source map",
                    jsonObject.containsKey("three"));
        assertEquals("Size must remain unchanged after source map mutation",
                     2, jsonObject.size());
    }
}
