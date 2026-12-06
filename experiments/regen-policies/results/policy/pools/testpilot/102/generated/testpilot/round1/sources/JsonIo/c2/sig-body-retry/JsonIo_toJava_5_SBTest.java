package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBTest {

    @Test
    public void testToJava() throws Exception {
        // Arrange – create a simple JsonObject and default ReadOptions
        JsonObject json = new JsonObject();
        json.put("key", "value");

        // ReadOptions is abstract; use its builder to obtain a concrete instance
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act – invoke the method under test
        Object result = JsonIo.toJava(json, readOptions);

        // Assert – the result should be a Map containing the same data we put in the JsonObject
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be a Map", result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("Map should contain exactly one entry", 1, map.size());
        assertEquals("Map should contain the key/value pair we added", "value", map.get("key"));
    }
}
