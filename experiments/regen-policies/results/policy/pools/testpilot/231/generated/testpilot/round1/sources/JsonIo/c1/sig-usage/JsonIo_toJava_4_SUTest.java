package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SUTest {

    @Test
    public void testToJava() throws Exception {
        // Prepare a simple JSON document
        String json = "{\"name\":\"John\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Build ReadOptions that request the result as generic JSON objects (i.e., Maps)
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Invoke the method under test
        Map<String, Object> result = JsonIo.toJava(in, options).asClass(Map.class);

        // Verify that the map contains the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertEquals("John", result.get("name"));
        // The JSON parser may return Integer, Long, Double etc.; we normalise to int for comparison
        assertTrue("Age should be a Number", result.get("age") instanceof Number);
        assertEquals(30, ((Number) result.get("age")).intValue());
    }
}
