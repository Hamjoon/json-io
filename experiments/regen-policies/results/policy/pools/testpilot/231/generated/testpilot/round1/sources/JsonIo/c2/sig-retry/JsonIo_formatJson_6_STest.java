package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_formatJson_6_STest {

    @Test
    public void testFormatJson() {
        // A compact JSON string
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"text\"}}";

        // Expected pretty‑printed JSON using the library's pretty printer directly.
        // JsonPrettyPrinter works with a parsed JSON object, not a raw string.
        Object parsed = JsonIo.read(compact);
        String expected = JsonPrettyPrinter.formatJson(parsed);

        // Actual result from the method under test
        String actual = JsonIo.formatJson(compact);

        // Verify that the formatted output matches the expected pretty‑printed version
        assertEquals(
                "JsonIo.formatJson should produce the same output as JsonPrettyPrinter.formatJson",
                expected,
                actual
        );

        // Additional sanity checks
        assertNotNull("Result should not be null for non‑null input", actual);
        assertTrue("Result should contain line separators", actual.contains("\n"));
        assertTrue("Result should contain indentation (two spaces)", actual.contains("  "));
    }
}
