package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SDTest {

    @Test
    public void testFormatJson() {
        // Minified JSON input
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // Expected pretty‑printed output (using LF line breaks as JsonPrettyPrinter does)
        // JsonIo.formatJson does **not** insert a space after the colon for string values,
        // and it does not insert a space before numeric values. The format is therefore:
        String expected = "{\n" +
                          "  \"name\":\"John\",\n" +
                          "  \"age\":30,\n" +
                          "  \"address\":{\n" +
                          "    \"city\":\"New York\",\n" +
                          "    \"zip\":\"10001\"\n" +
                          "  }\n" +
                          "}";

        // First formatting
        String formatted = JsonIo.formatJson(minified);
        assertEquals("Formatted JSON does not match expected pretty output", expected, formatted);

        // Idempotence: formatting an already formatted string should yield the same result
        String reformatted = JsonIo.formatJson(formatted);
        assertEquals("Re‑formatting already pretty JSON should be idempotent", expected, reformatted);
    }
}
