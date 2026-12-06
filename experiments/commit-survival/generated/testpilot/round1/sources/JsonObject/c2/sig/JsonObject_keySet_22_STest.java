package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link JsonObject#keySet()}.
 */
public class JsonObject_keySet_22_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a JsonObject and populate it with several entries.
        JsonObject json = new JsonObject();
        json.put("first", 1);
        json.put("second", "two");
        json.put("third", true);

        // Act: obtain the key set.
        Set<Object> keys = json.keySet();

        // Assert: the set reflects the keys that were added.
        assertNotNull("keySet should not be null", keys);
        assertEquals("keySet should contain exactly three keys", 3, keys.size());
        assertTrue("keySet should contain 'first'", keys.contains("first"));
        assertTrue("keySet should contain 'second'", keys.contains("second"));
        assertTrue("keySet should contain 'third'", keys.contains("third"));

        // Verify that the returned set is backed by the JsonObject:
        // removing a key from the set must remove the entry from the JsonObject.
        boolean removed = keys.remove("second");
        assertTrue("Removing an existing key should return true", removed);
        assertFalse("JsonObject should no longer contain the removed key", json.containsKey("second"));
        assertEquals("keySet size should shrink after removal", 2, keys.size());

        // Adding a new key directly to the JsonObject must be reflected in the key set.
        json.put("fourth", 4.0);
        assertTrue("keySet should reflect newly added key", keys.contains("fourth"));
        assertEquals("keySet size should grow after addition", 3, keys.size());
    }
}
