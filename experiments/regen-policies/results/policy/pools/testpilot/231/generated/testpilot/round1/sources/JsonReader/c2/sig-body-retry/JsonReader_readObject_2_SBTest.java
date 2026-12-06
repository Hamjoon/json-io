package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Type;

/**
 * Tests the {@code JsonReader#readObject(Type)} method.
 */
public class JsonReader_readObject_2_SBTest {

    @Test
    public void testReadObject() {
        // JSON representing a simple map
        String json = "{\"name\":\"John\",\"age\":30}";

        // The target type is a Map
        Type targetType = Map.class;

        // Use the static JsonReader method that accepts a JSON string and a target type
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) JsonReader.readObject(json, targetType);

        // Verify the result
        assertNotNull("Resulting map should not be null", result);
        assertEquals("John", result.get("name"));
        // The JSON parser may return Integer or Long; compare as Number
        assertTrue("Age should be a number", result.get("age") instanceof Number);
        assertEquals(30, ((Number) result.get("age")).intValue());
    }
}
