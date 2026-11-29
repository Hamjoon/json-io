package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_hasId_17_SBTest {

    @Test
    public void testHasId() throws Exception {
        // Create an instance of JsonValue (use reflection if no public constructor)
        JsonValue jsonValue;
        try {
            jsonValue = new JsonValue();
        } catch (Throwable t) {
            // Fallback to reflection‑based instantiation
            jsonValue = (JsonValue) JsonValue.class.getDeclaredConstructor().newInstance();
        }

        // Access the private 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // id > 0 should return true
        idField.setLong(jsonValue, 1L);
        assertTrue("hasId() should return true when id is positive", jsonValue.hasId());

        // id == 0 should return false
        idField.setLong(jsonValue, 0L);
        assertFalse("hasId() should return false when id is zero", jsonValue.hasId());

        // id < 0 should also return false
        idField.setLong(jsonValue, -5L);
        assertFalse("hasId() should return false when id is negative", jsonValue.hasId());
    }
}
