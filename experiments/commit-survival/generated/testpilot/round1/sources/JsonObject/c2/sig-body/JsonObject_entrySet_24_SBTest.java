package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

public class JsonObject_entrySet_24_SBTest {

    @Test
    public void testEntrySet() {
        // Arrange: create a JsonObject and populate it with known entries
        JsonObject json = new JsonObject();
        json.put("key1", 123);
        json.put("key2", "value");

        // Act: retrieve the entry set
        Set<Map.Entry<Object, Object>> entries = json.entrySet();

        // Assert: the entry set reflects the correct size and contents
        assertEquals("Entry set should contain exactly 2 entries", 2, entries.size());

        boolean foundKey1 = false;
        boolean foundKey2 = false;
        for (Map.Entry<Object, Object> e : entries) {
            if ("key1".equals(e.getKey())) {
                foundKey1 = true;
                assertEquals("Value for key1 should be 123", 123, e.getValue());
            } else if ("key2".equals(e.getKey())) {
                foundKey2 = true;
                assertEquals("Value for key2 should be \"value\"", "value", e.getValue());
            }
        }
        assertTrue("Entry set should contain key1", foundKey1);
        assertTrue("Entry set should contain key2", foundKey2);

        // Additionally verify that the entry set is backed by the JsonObject:
        // modify an entry via the set and ensure the underlying JsonObject reflects the change.
        for (Map.Entry<Object, Object> e : entries) {
            if ("key1".equals(e.getKey())) {
                e.setValue(456);
            }
        }
        assertEquals("After modifying via entrySet, JsonObject should reflect new value",
                456, json.get("key1"));
    }
}
