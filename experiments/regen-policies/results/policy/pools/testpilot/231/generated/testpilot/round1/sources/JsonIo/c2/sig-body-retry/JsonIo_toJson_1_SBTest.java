package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJson(Object, WriteOptions)}.
 */
public class JsonIo_toJson_1_SBTest {

    @Test
    public void testToJson() {
        // ----- arrange -------------------------------------------------------
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("num", 42);
        data.put("msg", "hello");

        // pretty‑print write options (compact options are the default)
        WriteOptions prettyOptions = WriteOptions.prettyPrint();

        // ----- act -----------------------------------------------------------
        // compact JSON – use the overload without explicit options (defaults)
        String compactJson = JsonIo.toJson(data);
        // pretty JSON – supply the pretty‑print options
        String prettyJson   = JsonIo.toJson(data, prettyOptions);

        // ----- assert ---------------------------------------------------------
        // basic sanity checks
        assertNotNull(compactJson);
        assertNotNull(prettyJson);

        // compact JSON should be a single line (no newline characters)
        assertFalse("Compact JSON should not contain line breaks", compactJson.contains("\n"));

        // both JSON strings must contain the expected key/value pairs
        assertThat(compactJson, Matchers.containsString("\"num\":42"));
        assertThat(compactJson, Matchers.containsString("\"msg\":\"hello\""));
        assertThat(prettyJson,   Matchers.containsString("\"num\":42"));
        assertThat(prettyJson,   Matchers.containsString("\"msg\":\"hello\""));

        // pretty JSON should contain line breaks (and indentation)
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));

        // Verify that JsonPrettyPrinter produces the same pretty output as JsonIo when
        // prettyPrint option is enabled.
        String prettyFromPrinter = JsonPrettyPrinter.prettyPrint(compactJson).trim();
        assertEquals("Pretty‑printed JSON should match JsonPrettyPrinter output",
                     prettyFromPrinter, prettyJson.trim());
    }
}
