package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJava(String)}.
 */
public class JsonIo_toJava_3_SBTest {

    @Test
    public void testToJava() {
        // Simple JSON object – we only need to verify that the conversion succeeds
        // and that the resulting Java object contains the expected field names and values.
        String json = "{\"name\":\"John\",\"age\":30}";

        // Call the method under test (using the overload that does not require ReadOptions).
        Object result = JsonIo.toJava(json);

        // Basic sanity checks.
        assertNotNull("Result of JsonIo.toJava must not be null", result);
        assertTrue("Result should be a Map", result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // Verify that the map contains the expected entries.
        assertEquals("John", map.get("name"));
        // JsonIo parses numbers as Long by default.
        assertEquals(30L, map.get("age"));
    }
}
