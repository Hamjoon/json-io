package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_clear_18_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange – create a concrete JsonValue (JsonObject) and give it non‑default state
        JsonValue jsonValue = new JsonObject();   // JsonObject is a concrete subclass of JsonValue

        Field idField = JsonValue.class.getDeclaredField("id");
        Field typeField = JsonValue.class.getDeclaredField("type");
        Field refIdField = JsonValue.class.getDeclaredField("refId");

        idField.setAccessible(true);
        typeField.setAccessible(true);
        refIdField.setAccessible(true);

        idField.setInt(jsonValue, 42);
        typeField.set(jsonValue, "customType");
        refIdField.set(jsonValue, Integer.valueOf(99));

        // Act – clear the JsonValue
        jsonValue.clear();

        // Assert – fields are reset to their default values
        assertEquals("id should be reset to -1 after clear()", -1, idField.getInt(jsonValue));
        assertNull("type should be null after clear()", typeField.get(jsonValue));
        assertNull("refId should be null after clear()", refIdField.get(jsonValue));
    }
}
