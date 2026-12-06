package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON with nested objects and arrays
        String compact = "{\"a\":1,\"b\":[true,false],\"c\":{\"d\":\"text\"}}";

        String expected = "{\n" +
                          "    \"a\":1,\n" +
                          "    \"b\":[\n" +
                          "        true,\n" +
                          "        false\n" +
                          "    ],\n" +
                          "    \"c\":{\n" +
                          "        \"d\":\"text\"\n" +
                          "    }\n" +
                          "}";

        assertEquals("Pretty‑printed JSON does not match expected formatting", expected,
                     JsonPrettyPrinter.prettyPrint(compact));

        // Primitive value – should be returned trimmed unchanged
        assertEquals("Primitive handling failed", "123",
                     JsonPrettyPrinter.prettyPrint(" 123 "));

        // Null input – should return null
        assertNull("Null handling failed", JsonPrettyPrinter.prettyPrint(null));

        // Empty string – should return empty string
        assertEquals("Empty string handling failed", "",
                     JsonPrettyPrinter.prettyPrint(""));
    }
}
