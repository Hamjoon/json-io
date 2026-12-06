package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

        // Use reflection to verify that internal fields have been nulled.
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);

        assertNull("jsonStore should be null after clear()", jsonStoreField.get(obj));
        assertNull("items should be null after clear()", itemsField.get(obj));
        assertNull("keys should be null after clear()", keysField.get(obj));
        assertNull("hash should be null after clear()", hashField.get(obj));

        // Also verify that calling clear on an already‑empty object does not throw.
        obj.clear(); // should be a no‑op
        assertTrue(obj.isEmpty());
    }
}
