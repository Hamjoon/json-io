package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // The default JsonIo output is compact (no pretty‑print) and fields are unordered.
        // Therefore we verify that the JSON contains the expected key/value pairs,
        // regardless of order.
        assertTrue("JSON should start with '{' and end with '}'", json.startsWith("{") && json.endsWith("}"));
        assertTrue("JSON should contain key \"a\" with value 1", json.contains("\"a\":1"));
        assertTrue("JSON should contain key \"b\" with value 2", json.contains("\"b\":2"));
        // Ensure there are exactly two entries (no extra commas or fields)
        assertEquals("JSON should contain exactly two key/value pairs",
                2, json.split(":").length - 1);
    }
}
