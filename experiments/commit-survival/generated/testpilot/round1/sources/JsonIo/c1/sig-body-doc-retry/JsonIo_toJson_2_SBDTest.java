package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBDTest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a simple map that will be serialized to JSON
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);

        // Use a ByteArrayOutputStream to capture the JSON output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Act – serialize using the default WriteOptions (null)
        JsonIo.toJson(baos, source, null);

        // Convert the written bytes back to a String
        String json = new String(baos.toByteArray(), StandardCharsets.UTF_8).trim();

        // Basic sanity checks on the raw JSON string
        assertTrue("JSON should start with '{' and end with '}'", json.startsWith("{") && json.endsWith("}"));
        assertTrue("JSON should contain key \"a\"", json.contains("\"a\""));
        assertTrue("JSON should contain key \"b\"", json.contains("\"b\""));

        // Verify that the JSON can be deserialized back to the original map
        @SuppressWarnings("unchecked")
        Map<String, Integer> result = (Map<String, Integer>) JsonIo.fromJson(json, Map.class);
        assertEquals("Deserialized map should be equal to the original", source, result);
    }
}
