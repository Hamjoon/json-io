package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Map;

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
        JsonReader objectReader = new JsonReader(jsonObject);

        // The parsed root is stored in a private field called "root"
        Field rootField = JsonReader.class.getDeclaredField("root");
        rootField.setAccessible(true);
        Object root = rootField.get(objectReader);

        // Verify that the internal representation is a JsonObject (name contains "JsonObject")
        assertThat(root.getClass().getSimpleName(), Matchers.containsString("JsonObject"));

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
        JsonReader numberReader = new JsonReader(jsonNumber);
        Field numRootField = JsonReader.class.getDeclaredField("root");
        numRootField.setAccessible(true);
        Object numRoot = numRootField.get(numberReader);

        // Convert the primitive root to Integer
        Object intResult = numberReader.toJava(Integer.class, numRoot);
        assertTrue(intResult instanceof Integer);
        assertEquals(123, intResult);
    }
}
