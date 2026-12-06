package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JavaObjectBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBTest {

    @Test
    public void testToJava() {
        // Arrange: create a simple POJO represented as a Map and serialize it to a JsonObject
        Map<String, Object> original = new HashMap<>();
        original.put("name", "Bob");
        original.put("age", 42);

        JsonObject json = JsonIo.toJson(original, new WriteOptions());

        // Act: convert the JsonObject back to a JavaObjectBuilder and read the resulting object
        JavaObjectBuilder builder = JsonIo.toJava(json, new ReadOptions());
        assertNotNull("JavaObjectBuilder should not be null", builder);

        Object result = builder.read();

        // Assert: the result should be a Map with the same contents as the original
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) result;

        assertEquals("Bob", resultMap.get("name"));
        assertEquals(42, resultMap.get("age"));
        assertEquals(original.size(), resultMap.size());
    }
}
