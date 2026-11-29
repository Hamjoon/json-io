package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_setValue_10_SBTest {

    @Test
    public void testSetValue() throws Exception {
        // Arrange – create a fresh JsonObject and a sample value
        JsonObject jsonObject = new JsonObject();
        String expected = "sample value";

        // Act – set the value
        jsonObject.setValue(expected);

        // -----------------------------------------------------------------
        // Verify that the internal jsonStore contains the value under the
        // key that JsonObject uses for its single‑value representation.
        // In json‑io the key is a private static final String named VALUE
        // with the literal value "value".  Rather than depend on the exact
        // field name (which can change between library versions), we use
        // the known literal.
        // -----------------------------------------------------------------
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonStore = (Map<String, Object>) jsonStoreField.get(jsonObject);

        final String VALUE_KEY = "value";   // the constant used by JsonObject

        assertTrue("jsonStore should contain the VALUE key", jsonStore.containsKey(VALUE_KEY));
        assertEquals("jsonStore should map VALUE key to the supplied object",
                expected, jsonStore.get(VALUE_KEY));

        // -----------------------------------------------------------------
        // Verify that the cached hash code is cleared after setValue().
        // JsonObject caches its hash code in a transient int field named
        // 'hash'.  After mutating the object the cache must be reset to 0.
        // -----------------------------------------------------------------
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        int hash = (int) hashField.get(jsonObject);
        assertEquals("hash field should be cleared (0) after setValue()", 0, hash);
    }
}
