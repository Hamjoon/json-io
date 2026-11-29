package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_clear_18_SBTest {

    @Test
    public void testClear() throws Exception {
        // Arrange: create a JsonValue and force its internal state to non‑default values
        JsonValue jsonValue = new JsonValue();

        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setInt(jsonValue, 42);

        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(jsonValue, "someType");

        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, Integer.valueOf(7));

        // Act: clear the JsonValue
        jsonValue.clear();

        // Assert: internal fields have been reset to their default values
        assertEquals("id should be reset to -1 after clear()", -1, idField.getInt(jsonValue));
        assertNull("type should be null after clear()", typeField.get(jsonValue));
        assertNull("refId should be null after clear()", refIdField.get(jsonValue));
    }
}
