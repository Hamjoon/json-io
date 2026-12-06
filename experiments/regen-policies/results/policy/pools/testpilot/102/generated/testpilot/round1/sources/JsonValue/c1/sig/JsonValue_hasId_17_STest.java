package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 */
public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() {
        // JsonValue without an id should report false
        JsonValue withoutId = new JsonValue(null);
        assertFalse("hasId() should be false when id is not set", withoutId.hasId());

        // JsonValue with an id should report true
        JsonValue withId = new JsonValue(null);
        try {
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(withId, 123L);   // any non‑null Long value
        } catch (Exception e) {
            fail("Unable to set private id field via reflection: " + e);
        }

        assertTrue("hasId() should be true when id is set", withId.hasId());
    }
}
