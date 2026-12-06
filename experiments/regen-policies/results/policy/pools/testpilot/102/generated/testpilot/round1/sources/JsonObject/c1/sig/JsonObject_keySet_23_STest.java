package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link JsonObject#keySet()}.
 */
public class JsonObject_keySet_23_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a JsonObject and populate it with a variety of keys
        JsonObject json = new JsonObject();
        json.put("stringKey", 123);
        json.put(42, "numericKey");
        json.put(null, "nullKey");

        // Act: obtain the key set
        Set<Object> keys = json.keySet();

        // Assert: the set contains exactly the keys we added
        assertEquals("Key set size should match number of entries", 3, keys.size());
        assertTrue("Key set should contain the string key", keys.contains("stringKey"));
        assertTrue("Key set should contain the numeric key", keys.contains(42));
        assertTrue("Key set should contain the null key", keys.contains(null));

        // Verify that the key set is backed by the JsonObject (modifications affect the map)
        Iterator<Object> it = keys.iterator();
        while (it.hasNext()) {
            Object key = it.next();
            if ("stringKey".equals(key)) {
                it.remove(); // remove via iterator
                break;
            }
        }

        // After removal, the JsonObject should no longer contain the removed key
        assertFalse("JsonObject should no longer contain the removed key", json.containsKey("stringKey"));
        assertEquals("JsonObject size should be reduced after removal via keySet", 2, json.size());

        // The key set should reflect the current state of the JsonObject
        assertFalse("Key set should no longer contain the removed key", keys.contains("stringKey"));
        assertEquals("Key set size should reflect removal", 2, keys.size());
    }
}
