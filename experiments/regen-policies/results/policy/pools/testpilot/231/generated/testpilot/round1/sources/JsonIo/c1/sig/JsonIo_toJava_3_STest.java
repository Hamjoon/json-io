package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.List;

/**
 * Tests for {@link JsonIo#toJava(String, ReadOptions)}.
 */
public class JsonIo_toJava_3_STest {

    @Test
    public void testToJava() {
        // JSON containing a mixture of primitive types and a collection
        String json = "{\"name\":\"Alice\",\"age\":25,\"active\":true,\"list\":[1,2,3]}";

        // Pass null for ReadOptions to use the library defaults
        Object result = JsonIo.toJava(json, null);

        // The result should be a Map representing the JSON object
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // Verify each field was deserialized correctly
        assertEquals("Alice", map.get("name"));
        assertEquals(25, ((Number) map.get("age")).intValue());
        assertEquals(Boolean.TRUE, map.get("active"));

        // Verify the list was deserialized as a List with the expected contents
        Object listObj = map.get("list");
        assertTrue("list field should be a List", listObj instanceof List);
        @SuppressWarnings("unchecked")
        List<Integer> list = (List<Integer>) listObj;
        assertThat(list, Matchers.contains(1, 2, 3));
    }
}
