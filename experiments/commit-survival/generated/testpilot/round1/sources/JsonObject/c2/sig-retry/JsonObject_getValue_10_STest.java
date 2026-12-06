package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_10_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a JsonObject and populate it with some data
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Cedar");
        jsonObject.put("year", 2023);
        jsonObject.put("active", Boolean.TRUE);

        // The JsonObject may not automatically set its internal value when entries are added.
        // Explicitly set the value to the JsonObject itself so that getValue() returns a non‑null Map.
        jsonObject.setValue(jsonObject);

        // Act: retrieve the underlying value
        Object value = jsonObject.getValue();

        // Assert: the value should be a Map containing the same entries
        assertNotNull("getValue() should not return null", value);
        assertTrue("getValue() should return a Map", value instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) value;

        assertEquals("Cedar", map.get("name"));
        assertEquals(2023, map.get("year"));
        assertEquals(Boolean.TRUE, map.get("active"));
        assertEquals(3, map.size());
    }
}
