package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_hasId_17_SDTest {

    @Test
    public void testHasId() throws Exception {
        // Use a concrete subclass of JsonValue – JsonObject – to instantiate an object.
        JsonValue jsonValue = new JsonObject();

        // The private field that stores the id (named "id" in the source)
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // 1. Verify the default state (id == -1) → hasId() must be false
        assertEquals("Default id should be -1", -1L, idField.getLong(jsonValue));
        assertFalse("hasId() should be false for default id -1", jsonValue.hasId());

        // 2. Set id to 0 → still not a valid id
        idField.setLong(jsonValue, 0L);
        assertEquals("Id should be 0 after setting", 0L, idField.getLong(jsonValue));
        assertFalse("hasId() should be false for id 0", jsonValue.hasId());

        // 3. Set id to a positive value (1) → now a valid id
        idField.setLong(jsonValue, 1L);
        assertEquals("Id should be 1 after setting", 1L, idField.getLong(jsonValue));
        assertTrue("hasId() should be true for id 1", jsonValue.hasId());

        // 4. Set id to another positive value (12345) → still a valid id
        idField.setLong(jsonValue, 12345L);
        assertEquals("Id should be 12345 after setting", 12345L, idField.getLong(jsonValue));
        assertTrue("hasId() should be true for id 12345", jsonValue.hasId());
    }
}
