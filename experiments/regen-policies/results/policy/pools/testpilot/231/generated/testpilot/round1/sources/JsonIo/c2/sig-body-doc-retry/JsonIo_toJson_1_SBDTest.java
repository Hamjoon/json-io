package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_1_SBDTest {

    @Test
    public void testToJson() {
        // Arrange – a deterministic map so the JSON order is predictable
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", "Alice");
        data.put("age", 30);
        data.put("active", true);

        // Act – serialize with default (null) options
        String defaultJson = JsonIo.toJson(data, null);

        // Assert – default JSON is not null and can be deserialized back to the original map
        assertNotNull("Resulting JSON string should not be null", defaultJson);
        // The default output may contain type information, but the key/value pairs must be present.
        // Instead of string‑contains checks that are fragile (e.g. number formatting), deserialize
        // and compare the map contents.
        @SuppressWarnings("unchecked")
        Map<String, Object> roundTrip = JsonIo.fromJson(defaultJson, Map.class);
        assertEquals("Round‑trip map should have the same size", data.size(), roundTrip.size());
        assertEquals("Name field should be preserved", data.get("name"), roundTrip.get("name"));
        assertEquals("Age field should be preserved", data.get("age"), roundTrip.get("age"));
        assertEquals("Active field should be preserved", data.get("active"), roundTrip.get("active"));

        // The default JSON should be compact (no line breaks)
        assertFalse("Default JSON should not contain line breaks", defaultJson.contains("\n"));

        // Act – serialize with pretty‑print enabled
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        String prettyJson = JsonIo.toJson(data, prettyOptions);

        // Assert – pretty JSON contains line breaks and indentation while preserving content
        assertNotNull("Pretty JSON string should not be null", prettyJson);
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        // Json‑io uses two spaces for indentation by default
        assertTrue("Pretty JSON should contain indentation (two spaces)", prettyJson.contains("  "));

        // Verify that pretty JSON still round‑trips to the original map
        @SuppressWarnings("unchecked")
        Map<String, Object> prettyRoundTrip = JsonIo.fromJson(prettyJson, Map.class);
        assertEquals("Pretty round‑trip map should have the same size", data.size(), prettyRoundTrip.size());
        assertEquals("Name field should be preserved in pretty JSON", data.get("name"), prettyRoundTrip.get("name"));
        assertEquals("Age field should be preserved in pretty JSON", data.get("age"), prettyRoundTrip.get("age"));
        assertEquals("Active field should be preserved in pretty JSON", data.get("active"), prettyRoundTrip.get("active"));
    }
}
