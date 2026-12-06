package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // Null and empty handling
        assertNull("prettyPrint(null) should return null", JsonPrettyPrinter.prettyPrint(null));
        assertEquals("prettyPrint(\"\") should return empty string", "", JsonPrettyPrinter.prettyPrint(""));

        // Primitive values (number, boolean, string, null) are returned trimmed
        assertEquals("123", JsonPrettyPrinter.prettyPrint(" 123 "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("  \"hello\"  "));
        assertEquals("null", JsonPrettyPrinter.prettyPrint(" null "));

        // Complex JSON formatting
        String compactJson = "{\"a\":1,\"b\":[{\"c\":2},3],\"d\":null}";
        String expectedPretty =
                "{\n" +
                "    \"a\":1,\n" +
                "    \"b\":[\n" +
                "        {\n" +
                "            \"c\":2\n" +
                "        },\n" +
                "        3\n" +
                "    ],\n" +
                "    \"d\":null\n" +
                "}";

        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);
        assertEquals("Formatted JSON does not match expected pretty‑print output", expectedPretty, actualPretty);
    }
}
