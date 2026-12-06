package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_STest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":4}}";

        // Expected pretty‑printed output (2‑space indentation) matching the actual formatter
        String expected = "{\n" +
                "  \"a\":[1,\n" +
                "  \"b\":[\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"c\":{\n" +
                "    \"d\":4\n" +
                "  }\n" +
                "}";

        // Exercise the method under test
        String actual = JsonPrettyPrinter.prettyPrint(compact);

        // Verify the result matches the expected pretty‑printed JSON
        assertEquals(expected, actual);
    }
}
