package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // Null input should be returned as null
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // Empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // Primitive values should be returned unchanged (after trimming)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("\"string\"", JsonPrettyPrinter.prettyPrint("\"string\""));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));

        // Compact JSON object with nested array should be pretty‑printed with 4‑space indentation
        String compact = "{\"a\":1,\"b\":[2,3]}";
        String expected =
                "{\n" +
                "    \"a\":1,\n" +
                "    \"b\":[\n" +
                "        2,\n" +
                "        3\n" +
                "    ]\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));

        // Compact JSON array of objects should also be pretty‑printed correctly
        String compactArray = "[{\"x\":10},{\"y\":20}]";
        String expectedArray =
                "[\n" +
                "    {\n" +
                "        \"x\":10\n" +
                "    },\n" +
                "    {\n" +
                "        \"y\":20\n" +
                "    }\n" +
                "]";
        assertEquals(expectedArray, JsonPrettyPrinter.prettyPrint(compactArray));
    }
}
