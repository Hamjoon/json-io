package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBDTest {

    @Test
    public void testFormatJson() {
        // Compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3]}";

        // Call the method under test
        String formatted = JsonIo.formatJson(compact);

        // Build the expected pretty‑printed JSON (2‑space indent, spaces around ':')
        String nl = System.lineSeparator();
        String expected = "{" + nl +
                "  \"a\" : 1," + nl +
                "  \"b\" : [" + nl +
                "    2," + nl +
                "    3" + nl +
                "  ]" + nl +
                "}";

        // Verify the formatting matches exactly
        assertEquals("The JSON should be pretty‑printed with proper indentation and line breaks",
                expected, formatted);

        // Verify that a null argument is rejected (JsonPrettyPrinter throws NPE/IAE)
        try {
            JsonIo.formatJson(null);
            fail("Expected an exception when formatting a null JSON string");
        } catch (NullPointerException | IllegalArgumentException ignored) {
            // Expected path – the implementation should not accept null.
        }
    }
}
