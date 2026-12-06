package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_hasId_17_SBTest {

    @Test
    public void testHasId() throws Exception {
        // Create an instance of JsonValue using the public no‑arg constructor.
        JsonValue jsonValue = new JsonValue();

        // Access the private 'id' field via reflection.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // Case 1: id == 0  → hasId() must return false.
        idField.setLong(jsonValue, 0L);
        assertFalse("hasId() should be false when id is 0", jsonValue.hasId());

        // Case 2: id > 0  → hasId() must return true.
        idField.setLong(jsonValue, 123L);
        assertTrue("hasId() should be true when id is positive", jsonValue.hasId());

        // Case 3: id < 0  → hasId() must return false (defensive check).
        idField.setLong(jsonValue, -5L);
        assertFalse("hasId() should be false when id is negative", jsonValue.hasId());
    }
}
