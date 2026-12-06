package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_hasId_17_SDTest {

    @Test
    public void testHasId() throws Exception {
        // JsonValue starts with id = -1, therefore hasId() must be false
        JsonValue jsonValue = new JsonValue(null);
        assertFalse("Default JsonValue should not have a valid id", jsonValue.hasId());

        // Use reflection to manipulate the private 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // id = 0 is also not a valid id
        idField.setLong(jsonValue, 0L);
        assertFalse("JsonValue with id 0 should not have a valid id", jsonValue.hasId());

        // id = 1 (or any positive number) is considered a valid id
        idField.setLong(jsonValue, 1L);
        assertTrue("JsonValue with positive id should have a valid id", jsonValue.hasId());

        // id = 42 (another positive example) should also be valid
        idField.setLong(jsonValue, 42L);
        assertTrue("JsonValue with positive id should have a valid id", jsonValue.hasId());
    }
}
