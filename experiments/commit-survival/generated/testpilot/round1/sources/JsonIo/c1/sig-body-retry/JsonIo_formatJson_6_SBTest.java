package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBTest {

    @Test
    public void testFormatJson() {
        // Compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"text\"}}";

        // Expected pretty‑printed JSON as produced by JsonIo.formatJson
        // JsonIo formats without a space after the colon and without a space after '['
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":[\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ],\n" +
                          "  \"c\":{\n" +
                          "    \"d\":\"text\"\n" +
                          "  }\n" +
                          "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(compact);

        // Verify that the output matches the expected pretty‑printed JSON
        assertEquals("The JSON should be formatted with proper indentation and line breaks",
                     expected, actual);
    }
}
