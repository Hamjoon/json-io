package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#hasId()} method.
 */
public class JsonValue_hasId_17_SBTest {

    @Test
    public void testHasId() throws Exception {
        // Create a concrete instance of the abstract JsonValue via an anonymous subclass
        JsonValue jsonValue = new JsonValue() {};

        // Access the private 'id' field via reflection
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // Case 1: id = -5 (should be false)
        idField.setLong(jsonValue, -5L);
        assertFalse("hasId() should return false for negative id", jsonValue.hasId());

        // Case 2: id = 0 (should be false)
        idField.setLong(jsonValue, 0L);
        assertFalse("hasId() should return false for zero id", jsonValue.hasId());

        // Case 3: id = 1 (should be true)
        idField.setLong(jsonValue, 1L);
        assertTrue("hasId() should return true for positive id", jsonValue.hasId());

        // Case 4: id = Long.MAX_VALUE (should be true)
        idField.setLong(jsonValue, Long.MAX_VALUE);
        assertTrue("hasId() should return true for very large positive id", jsonValue.hasId());
    }
}
