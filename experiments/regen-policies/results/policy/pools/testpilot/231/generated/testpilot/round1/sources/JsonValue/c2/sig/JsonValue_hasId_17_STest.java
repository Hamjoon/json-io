package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class JsonValue_hasId_17_STest {

    @Test
    public void testHasId() throws Exception {
        // Create an instance of JsonValue using reflection (no‑arg constructor may be private)
        JsonValue jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();

        // By default the internal id should be null → hasId() must return false
        assertFalse("hasId() should be false when id is not set", jsonValue.hasId());

        // Force‑set the private 'id' field to a non‑null value
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(jsonValue, 42L);   // any non‑null value (Long) is sufficient

        // Now hasId() must return true
        assertTrue("hasId() should be true when id is set", jsonValue.hasId());
    }
}
