package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code put(Object, Object)} method of {@link JsonObject}.
 * The test verifies that:
 * <ul>
 *   <li>The method returns {@code null} when inserting a new key.</li>
 *   <li>The method returns the previous value when overwriting an existing key.</li>
 *   <li>The internal {@code hash} cache field is cleared (set to {@code null}) after each put.</li>
 *   <li>The stored value can be retrieved via {@code get(Object)}.</li>
 * </ul>
 */
public class JsonObject_put_17_SBUTest {

    @Test
    public void testPut() throws Exception {
        // Create a fresh JsonObject instance.
        JsonObject json = new JsonObject();

        // -----------------------------------------------------------------
        // 1. Insert a new key/value pair.
        // -----------------------------------------------------------------
        Object previous = json.put("key1", "value1");
        // No previous value should be present.
        assertNull("First put should return null because the key did not exist", previous);
        // The value should be retrievable.
        assertEquals("value1", json.get("key1"));

        // Verify that the internal hash cache has been cleared.
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNull("Internal hash field should be null after put", hashField.get(json));

        // -----------------------------------------------------------------
        // 2. Overwrite the existing key with a new value.
        // -----------------------------------------------------------------
        Object previous2 = json.put("key1", "value2");
        // The previous value should be returned.
        assertEquals("value1", previous2);
        // The new value should be stored.
        assertEquals("value2", json.get("key1"));

        // Ensure the hash field is still cleared after the second put.
        assertNull("Internal hash field should remain null after second put", hashField.get(json));
    }
}
