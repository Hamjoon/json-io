package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import com.cedarsoftware.io.ReadOptions;

/**
 * Tests for {@link JsonReader#toJava(java.lang.reflect.Type, Object)}.
 */
public class JsonReader_toJava_3_SBDTest {

    @Test
    public void testToJava() throws Exception {
        // ------------------------------------------------------------
        // 1) Root‑level JsonObject should be converted to a Java Map
        // ------------------------------------------------------------
        String jsonObject = "{\"name\":\"John\",\"age\":30}";

        // Parse the JSON string – JsonReader provides a static helper that returns the
        // internal representation (a JsonObject implementation).
        Object root = JsonReader.readObject(jsonObject);

        // Verify that the internal representation is a JsonObject (class name contains "JsonObject")
        assertThat(root.getClass().getSimpleName(), Matchers.containsString("JsonObject"));

        // Create a JsonReader instance – the constructor only requires a ReadOptions object.
        // The options are not used by the toJava() method for this test.
        JsonReader objectReader = new JsonReader(new ReadOptions());

        // Convert the JsonObject to a Map
        Object mapResult = objectReader.toJava(Map.class, root);
        assertTrue(mapResult instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) mapResult;
        assertEquals("John", map.get("name"));
        assertEquals(30, ((Number) map.get("age")).intValue());

        // ------------------------------------------------------------
        // 2) Root‑level primitive should be converted to the requested type
        // ------------------------------------------------------------
        String jsonNumber = "123";

        // Parse the primitive JSON value
        Object numRoot = JsonReader.readObject(jsonNumber);

        // Convert the primitive root to Integer
        Object intResult = objectReader.toJava(Integer.class, numRoot);
        assertTrue(intResult instanceof Integer);
        assertEquals(123, intResult);
    }
}
