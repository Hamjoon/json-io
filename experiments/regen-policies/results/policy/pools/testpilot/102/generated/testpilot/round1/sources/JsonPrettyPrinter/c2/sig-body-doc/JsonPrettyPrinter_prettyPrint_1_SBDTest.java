package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDTest {

    @Test
    public void testPrettyPrint() {
        // 1. Null input should be returned unchanged (null)
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // 2. Empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // 3. Primitive values should be returned unchanged (after trimming)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("  123  "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertEquals("\"text\"", JsonPrettyPrinter.prettyPrint(" \"text\" "));

        // 4. Compact JSON should be pretty‑printed with expected indentation (2 spaces per level)
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"text\"}}";
        String expected =
                "{\n" +
                "  \"a\":1,\n" +
                "  \"b\":[\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"c\":{\n" +
                "    \"d\":\"text\"\n" +
                "  }\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
