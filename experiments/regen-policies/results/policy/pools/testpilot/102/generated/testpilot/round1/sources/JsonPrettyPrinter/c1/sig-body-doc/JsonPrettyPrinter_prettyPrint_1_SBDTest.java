package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDTest {

    @Test
    public void testPrettyPrint() {
        // Null input should be returned unchanged
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // Empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // Primitive values should be returned unchanged (after trimming)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("  123  "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertEquals("\"text\"", JsonPrettyPrinter.prettyPrint(" \"text\" "));

        // Compact JSON should be pretty‑printed with proper indentation (4 spaces per level)
        String compact = "{\"a\":1,\"b\":[true,false],\"c\":{\"d\":\"text\"}}";
        String expected =
                "{\n" +
                "    \"a\":1,\n" +
                "    \"b\":[\n" +
                "        true,\n" +
                "        false\n" +
                "    ],\n" +
                "    \"c\":{\n" +
                "        \"d\":\"text\"\n" +
                "    }\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
