package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_STest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a deterministic map so the JSON order is predictable
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("int", 42);
        data.put("bool", true);
        data.put("text", "hello");

        // Act – write with pretty‑print enabled
        WriteOptions prettyOptions = new WriteOptions();
        prettyOptions.prettyPrint = true;          // set pretty‑print directly (builder not available)
        ByteArrayOutputStream prettyOut = new ByteArrayOutputStream();
        JsonIo.toJson(prettyOut, data, prettyOptions);
        String prettyJson = prettyOut.toString(StandardCharsets.UTF_8.name());

        // Assert – pretty JSON contains line breaks and indentation
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        assertTrue("Pretty JSON should contain indentation spaces", prettyJson.contains("  "));

        // Act – write with default (compact) options
        WriteOptions compactOptions = new WriteOptions(); // defaults to compact (prettyPrint = false)
        ByteArrayOutputStream compactOut = new ByteArrayOutputStream();
        JsonIo.toJson(compactOut, data, compactOptions);
        String compactJson = compactOut.toString(StandardCharsets.UTF_8.name());

        // Assert – compact JSON must not contain any line breaks
        assertFalse("Compact JSON should not contain line breaks", compactJson.contains("\n"));
        // Verify that both outputs represent the same data (ignoring whitespace)
        assertEquals(
                compactJson.replaceAll("\\s+", ""),
                prettyJson.replaceAll("\\s+", "")
        );
    }
}
