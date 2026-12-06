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

        // Assert – default JSON is compact and contains the expected key/value pairs
        assertNotNull("Resulting JSON string should not be null", defaultJson);
        assertTrue("Default JSON should contain the name field",
                defaultJson.contains("\"name\":\"Alice\""));
        assertTrue("Default JSON should contain the age field",
                defaultJson.contains("\"age\":30"));
        assertTrue("Default JSON should contain the active field",
                defaultJson.contains("\"active\":true"));
        assertFalse("Default JSON should not contain line breaks",
                defaultJson.contains("\n"));

        // Act – serialize with pretty‑print enabled
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        String prettyJson = JsonIo.toJson(data, prettyOptions);

        // Assert – pretty JSON contains line breaks and indentation while preserving content
        assertNotNull("Pretty JSON string should not be null", prettyJson);
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        assertTrue("Pretty JSON should contain indentation (two spaces)", prettyJson.contains("  "));
        assertTrue("Pretty JSON should still contain the name field",
                prettyJson.contains("\"name\":\"Alice\""));
        assertTrue("Pretty JSON should still contain the age field",
                prettyJson.contains("\"age\":30"));
        assertTrue("Pretty JSON should still contain the active field",
                prettyJson.contains("\"active\":true"));
    }
}
