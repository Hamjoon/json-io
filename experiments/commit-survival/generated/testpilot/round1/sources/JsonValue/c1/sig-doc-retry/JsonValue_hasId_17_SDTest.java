package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;

/**
 * Tests for {@link JsonValue#hasId()}.
 *
 * The contract (as documented in the source) is:
 *   - An id of -1 indicates the JsonValue has not been assigned an id.
 *   - An id of 0 is also not considered a valid id.
 *   - Any id >= 1 is a valid id and {@code hasId()} should return {@code true}.
 */
public class JsonValue_hasId_17_SDTest {

    @Test
    public void testHasId() throws Exception {
        // Use a concrete JsonValue implementation (JsonObject) – the actual payload is irrelevant.
        JsonValue jsonValue = new JsonObject(new LinkedHashMap<>());

        // Access the private 'id' field via reflection.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);

        // 1. Default state (no id assigned) – expected false.
        // The constructor should initialise id to -1, but we set it explicitly for clarity.
        idField.setLong(jsonValue, -1L);
        assertFalse("hasId() should return false for id = -1", jsonValue.hasId());

        // 2. Id explicitly set to 0 – still not a valid id.
        idField.setLong(jsonValue, 0L);
        assertFalse("hasId() should return false for id = 0", jsonValue.hasId());

        // 3. Id set to a positive value – should be considered valid.
        idField.setLong(jsonValue, 1L);
        assertTrue("hasId() should return true for id = 1", jsonValue.hasId());

        // 4. Another positive value – still valid.
        idField.setLong(jsonValue, 12345L);
        assertTrue("hasId() should return true for id = 12345", jsonValue.hasId());
    }
}
