package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_hasId_17_SBDTest {

    @Test
    public void testHasId() throws Exception {
        // JsonValue starts with id = -1, therefore hasId() must be false
        JsonValue jsonValue = new JsonValue(null);
        assertFalse("Default id (-1) should not be considered a valid id", jsonValue.hasId());

        // Use reflection to manipulate the package‑private 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // id = 0 → still not a valid id
        idField.setLong(jsonValue, 0L);
        assertFalse("Id of 0 should not be considered a valid id", jsonValue.hasId());

        // id > 0 → valid id, hasId() should return true
        idField.setLong(jsonValue, 42L);
        assertTrue("Id greater than 0 should be considered a valid id", jsonValue.hasId());
    }
}
