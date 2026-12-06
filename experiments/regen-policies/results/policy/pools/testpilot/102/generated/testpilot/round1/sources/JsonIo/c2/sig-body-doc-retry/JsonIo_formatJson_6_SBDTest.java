package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBDTest {

    @Test
    public void testFormatJson() {
        // Minified JSON input
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // Expected pretty‑printed JSON (2‑space indentation, LF line endings)
        // JsonIo.formatJson does not insert a space after the colon, so the expected
        // string reflects that exact formatting.
        String expected = "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"address\":{\n" +
                "    \"city\":\"New York\",\n" +
                "    \"zip\":\"10001\"\n" +
                "  }\n" +
                "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(minified);

        // Verify the output matches the expected pretty format
        assertEquals("The formatted JSON should match the expected pretty‑printed representation",
                     expected, actual);
    }
}
