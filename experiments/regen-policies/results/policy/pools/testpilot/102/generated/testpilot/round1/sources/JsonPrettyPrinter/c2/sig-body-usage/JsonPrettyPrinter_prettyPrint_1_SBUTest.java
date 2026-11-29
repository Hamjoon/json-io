package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON with nested objects and arrays
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"],\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";
        String expected = "{\n" +
                "    \"name\":\"John\",\n" +
                "    \"age\":30,\n" +
                "    \"cars\":[\n" +
                "        \"Ford\",\n" +
                "        \"BMW\",\n" +
                "        \"Fiat\"\n" +
                "    ],\n" +
                "    \"address\":{\n" +
                "        \"city\":\"New York\",\n" +
                "        \"zip\":\"10001\"\n" +
                "    }\n" +
                "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));

        // Null input should be returned unchanged (null)
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // Empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // JSON containing escaped quotes inside a string
        String escaped = "{\"text\":\"He said \\\"Hello\\\"\"}";
        String expectedEscaped = "{\n" +
                "    \"text\":\"He said \\\"Hello\\\"\"\n" +
                "}";
        assertEquals(expectedEscaped, JsonPrettyPrinter.prettyPrint(escaped));
    }
}
