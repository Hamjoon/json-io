package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(java.io.OutputStream, Object, WriteOptions)}.
 */
public class JsonIo_toJson_2_SDTest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a deterministic map so the JSON field order is predictable
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("a", 1);
        source.put("b", "text");

        // Act – serialize to a ByteArrayOutputStream using default (null) WriteOptions
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonIo.toJson(baos, source, null);

        // The ByteArrayOutputStream is not closed by JsonIo; we can safely write more data if needed.
        // (No exception is expected here.)

        // Assert – the JSON output contains the expected key/value pairs
        String json = baos.toString("UTF-8");
        assertThat(json, Matchers.containsString("\"a\":1"));
        assertThat(json, Matchers.containsString("\"b\":\"text\""));
        // The JSON should start with '{' and end with '}' (no surrounding whitespace)
        assertTrue("JSON should start with '{' and end with '}'",
                json.trim().startsWith("{") && json.trim().endsWith("}"));
    }
}
