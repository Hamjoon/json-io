package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBTest {

    @Test
    public void testToJava() throws Exception {
        // Arrange: create a simple JsonObject and default ReadOptions
        JsonObject json = new JsonObject();
        json.put("name", "John Doe");
        json.put("age", 30);

        // Obtain a concrete ReadOptions instance via its builder
        ReadOptions options = ReadOptions.builder().build();

        // Act: invoke the static method under test
        Object result = JsonIo.toJava(json, options);

        // Assert: the result should be a Map containing the same data
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a Map", result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("John Doe", map.get("name"));
        assertEquals(30, ((Number) map.get("age")).intValue());
    }
}
