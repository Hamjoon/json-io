package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests the {@code JsonIo.toJava(String)} method.
 */
public class JsonIo_toJava_3_SBTest {

    @Test
    public void testToJava() {
        // Arrange: a simple JSON document
        String json = "{\"name\":\"John\",\"age\":30}";

        // Act: convert the JSON to a Java object (a Map in this case)
        Object result = JsonIo.toJava(json);

        // Assert: the result is a non‑null Map containing the expected entries
        assertNotNull("The deserialized object should not be null", result);
        assertTrue("The deserialized object should be a Map", result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        assertEquals("John", map.get("name"));
        assertEquals(30, ((Number) map.get("age")).intValue());
    }
}
