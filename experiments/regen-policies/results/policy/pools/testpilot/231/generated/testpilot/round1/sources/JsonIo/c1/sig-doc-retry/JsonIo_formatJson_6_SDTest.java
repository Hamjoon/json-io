package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonIo#formatJson(String)}.
 */
public class JsonIo_formatJson_6_SDTest {

    @Test
    public void testFormatJson() {
        // Minified JSON input
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // Expected pretty‑printed JSON (2‑space indentation, platform‑independent line separators)
        // JsonIo.formatJson formats without inserting a space after the colon or after commas.
        String nl = System.lineSeparator();
        String expected = "{" + nl +
                "  \"name\":\"John\"," + nl +
                "  \"age\":30," + nl +
                "  \"address\":{" + nl +
                "    \"city\":\"New York\"," + nl +
                "    \"zip\":\"10001\"" + nl +
                "  }" + nl +
                "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(minified);

        // Verify that the formatted output matches the expected pretty‑printed JSON
        assertEquals("The JSON should be formatted with proper indentation and line breaks", expected, actual);
    }
}
