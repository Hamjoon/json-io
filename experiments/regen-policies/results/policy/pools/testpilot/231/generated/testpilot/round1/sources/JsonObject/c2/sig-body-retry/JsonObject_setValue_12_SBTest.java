package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_setValue_12_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Force a non‑null hash value so we can verify that setValue clears it
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        hashField.set(jsonObject, 9999);   // any non‑null value

        // The value we will store
        String expected = "myTestValue";

        // Call the method under test
        jsonObject.setValue(expected);

        // Verify that the internal jsonStore map now contains the value
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> store = (Map<String, Object>) storeField.get(jsonObject);

        // JsonObject stores a primitive value under a single entry.
        // The exact key is an implementation detail, so we simply verify that
        // the map contains exactly one entry and that entry's value is the one we set.
        assertEquals("JsonObject should contain exactly one entry after setValue()", 1, store.size());
        assertTrue("JsonObject should store the supplied value", store.containsValue(expected));

        // Verify that the hash field has been cleared (set to null)
        assertNull("Hash must be cleared after setValue()", hashField.get(jsonObject));
    }
}
