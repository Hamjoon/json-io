package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBDTest {

    @Test
    public void testFormatJson() {
        // Minified JSON input
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // Expected pretty‑printed JSON (as produced by JsonPrettyPrinter)
        String expected = "{\n" +
                          "  \"name\": \"John\",\n" +
                          "  \"age\": 30,\n" +
                          "  \"address\": {\n" +
                          "    \"city\": \"New York\",\n" +
                          "    \"zip\": \"10001\"\n" +
                          "  }\n" +
                          "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(minified);

        // Verify that the output matches the expected pretty‑printed JSON
        assertEquals("The formatted JSON should match the expected pretty‑printed structure.", expected, actual);
    }
}
