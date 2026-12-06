package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_STest {

    @Test
    public void testFormatJson() {
        // Input JSON without any whitespace
        String input = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"e\"}}";

        // Expected pretty‑printed JSON (2‑space indentation, LF line endings)
        String expected = "{\n" +
                "  \"a\": 1,\n" +
                "  \"b\": [\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"c\": {\n" +
                "    \"d\": \"e\"\n" +
                "  }\n" +
                "}";

        String actual = JsonIo.formatJson(input);
        assertEquals("The JSON should be formatted with proper indentation and line breaks", expected, actual);
    }
}
