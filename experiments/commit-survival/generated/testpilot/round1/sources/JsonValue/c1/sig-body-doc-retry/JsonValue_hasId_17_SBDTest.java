package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#hasId()}.
 */
public class JsonValue_hasId_17_SBDTest {

    @Test
    public void testHasId() throws Exception {
        // 1. Default JsonValue (id should be -1) → hasId() = false
        JsonValue defaultValue = new JsonObject();
        assertFalse("Default JsonValue should not have a valid id", defaultValue.hasId());

        // 2. JsonValue with id = 0 (explicitly set via reflection) → hasId() = false
        JsonValue zeroIdValue = new JsonObject();
        setId(zeroIdValue, 0L);
        assertFalse("JsonValue with id 0 should not have a valid id", zeroIdValue.hasId());

        // 3. JsonValue with a positive id (e.g., 42) → hasId() = true
        JsonValue positiveIdValue = new JsonObject();
        setId(positiveIdValue, 42L);
        assertTrue("JsonValue with positive id should have a valid id", positiveIdValue.hasId());
    }

    /**
     * Utility method to set the private {@code id} field of {@link JsonValue}.
     *
     * @param jsonValue the JsonValue instance whose id should be set
     * @param id        the id to set
     * @throws Exception if reflection fails
     */
    private static void setId(JsonValue jsonValue, long id) throws Exception {
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.setLong(jsonValue, id);
    }
}
