package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() throws Exception {
        // Create a fresh JsonValue – it should not have an id yet.
        JsonValue jv = new JsonValue();
        assertFalse("Initially hasId() must return false", jv.hasId());

        // Try to assign an id using a public setter if it exists.
        try {
            java.lang.reflect.Method setId = JsonValue.class.getMethod("setId", Long.class);
            setId.invoke(jv, 123L);
        } catch (NoSuchMethodException e) {
            // No public setter – fall back to direct field access.
            java.lang.reflect.Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(jv, 123L);
        }

        // After an id is present, hasId() must return true.
        assertTrue("After setting an id, hasId() must return true", jv.hasId());
    }
}
