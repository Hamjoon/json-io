package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

    @Test
    public void testPrettyPrint() {
        // null input should be returned as null
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // primitive values should be returned trimmed
        assertEquals("123", JsonPrettyPrinter.prettyPrint(" 123 "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ntrue"));
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("\"hello\""));

        // complex JSON should be pretty‑printed with proper indentation and newlines
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":4}}";
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":[\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ],\n" +
                          "  \"c\":{\n" +
                          "    \"d\":4\n" +
                          "  }\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
