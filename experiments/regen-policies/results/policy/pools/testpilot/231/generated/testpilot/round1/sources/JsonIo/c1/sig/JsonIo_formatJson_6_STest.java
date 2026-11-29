package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_STest {

    @Test
    public void testFormatJson() {
        // a compact JSON string
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"text\"}}";

        // the expected pretty‑printed representation produced by JsonIo.formatJson
        String expected = "{\n" +
                          "  \"a\" : 1,\n" +
                          "  \"b\" : [\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ],\n" +
                          "  \"c\" : {\n" +
                          "    \"d\" : \"text\"\n" +
                          "  }\n" +
                          "}";

        String formatted = JsonIo.formatJson(compact);

        // Verify that the formatted output matches the expected pretty‑printed JSON
        assertEquals("Formatted JSON does not match the expected pretty‑printed output", expected, formatted);
    }
}
