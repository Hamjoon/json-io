package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBTest {

    @Test
    public void testFormatJson() {
        // Minified JSON input
        String input = "{\"a\":1,\"b\":[2,3]}";

        // Expected pretty‑printed JSON output (2‑space indentation, no space after colon)
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":[\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(input);

        // Verify that the pretty‑printed result matches the expectation
        assertEquals("JsonIo.formatJson should produce correctly formatted JSON", expected, actual);
    }
}
