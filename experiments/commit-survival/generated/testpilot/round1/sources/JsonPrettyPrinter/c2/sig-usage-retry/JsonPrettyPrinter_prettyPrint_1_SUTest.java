package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SUTest {

    @Test
    public void testPrettyPrint() {
        // compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":4}}";

        // expected pretty‑printed JSON (2‑space indentation, no space after colon)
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

        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
