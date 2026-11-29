package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#put(Object, Object)}.
 */
public class JsonObject_put_19_SBTest {

    @Test
    public void testPut() throws Exception {
        // Create a fresh JsonObject
        JsonObject jo = new JsonObject();

        // -----------------------------------------------------------------
        // 1. Verify that the method returns the previous value (null on first put)
        // -----------------------------------------------------------------
        Object previous = jo.put("firstKey", "firstValue");
        assertNull("First insertion should return null", previous);
        assertEquals("Stored value must match the inserted one", "firstValue", jo.get("firstKey"));

        // -----------------------------------------------------------------
        // 2. Verify that a subsequent put returns the old value
        // -----------------------------------------------------------------
        previous = jo.put("firstKey", "secondValue");
        assertEquals("Second insertion should return the previous value", "firstValue", previous);
        assertEquals("Value must be replaced with the new one", "secondValue", jo.get("firstKey"));

        // -----------------------------------------------------------------
        // 3. Verify that the internal hash cache is cleared on each put
        // -----------------------------------------------------------------
        // Force a non‑null value into the private 'hash' field (it is an Integer)
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(jo, Integer.valueOf(12345));   // any non‑null Integer

        // Perform a put – the method should null‑out the hash field
        jo.put("anotherKey", "anotherValue");
        assertNull("The 'hash' field must be cleared (set to null) after put()", hashField.get(jo));

        // -----------------------------------------------------------------
        // 4. Verify that the isMap flag becomes true when both KEYS and ITEMS are present
        // -----------------------------------------------------------------
        // Ensure the flag starts as false
        Field isMapField = JsonObject.class.getDeclaredField("isMap");
        isMapField.setAccessible(true);
        assertFalse("isMap should initially be false", isMapField.getBoolean(jo));

        // Insert the first special key (KEYS)
        jo.put(JsonObject.KEYS, "someKeys");
        // Insert the second special key (ITEMS) – this should trigger isMap = true
        jo.put(JsonObject.ITEMS, "someItems");

        assertTrue("isMap must be true after both KEYS and ITEMS are present",
                isMapField.getBoolean(jo));
    }
}
