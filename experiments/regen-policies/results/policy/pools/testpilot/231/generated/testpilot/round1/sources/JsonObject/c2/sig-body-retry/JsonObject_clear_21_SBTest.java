package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link JsonObject#clear()}.
 */
public class JsonObject_clear_21_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a JsonObject and populate it with a few entries.
        JsonObject obj = new JsonObject();
        obj.put("one", 1);
        obj.put("two", "second");
        obj.put("three", true);

        // Verify pre‑condition: the object contains the entries.
        assertEquals(3, obj.size());
        assertFalse(obj.isEmpty());
        assertEquals(1, obj.get("one"));
        assertEquals("second", obj.get("two"));
        assertEquals(Boolean.TRUE, obj.get("three"));

        // Act: clear the JsonObject.
        obj.clear();

        // Assert: the map is empty.
        assertTrue(obj.isEmpty());
        assertEquals(0, obj.size());

        // Use reflection to verify that internal fields have been cleared appropriately.
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        Object jsonStore = jsonStoreField.get(obj);
        // jsonStore is expected to be an empty map after clear (not necessarily null).
        assertTrue("jsonStore should be empty after clear()", jsonStore instanceof Map && ((Map<?, ?>) jsonStore).isEmpty());

        // The other internal fields may be null or left untouched depending on implementation.
        // We only verify that they are either null or, if they are collections/maps, they are empty.
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object items = itemsField.get(obj);
        if (items instanceof Map) {
            assertTrue("items map should be empty after clear()", ((Map<?, ?>) items).isEmpty());
        } else {
            assertNull("items should be null after clear()", items);
        }

        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object keys = keysField.get(obj);
        if (keys instanceof Map) {
            assertTrue("keys map should be empty after clear()", ((Map<?, ?>) keys).isEmpty());
        } else {
            assertNull("keys should be null after clear()", keys);
        }

        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        Object hash = hashField.get(obj);
        if (hash instanceof Map) {
            assertTrue("hash map should be empty after clear()", ((Map<?, ?>) hash).isEmpty());
        } else {
            assertNull("hash should be null after clear()", hash);
        }

        // Also verify that calling clear on an already‑empty object does not throw.
        obj.clear(); // should be a no‑op
        assertTrue(obj.isEmpty());
    }
}
