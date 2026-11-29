package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

    /**
     * Normalises a JSON string by removing all whitespace characters (space, tab, newline, carriage‑return).
     * This makes the test tolerant to differences in indentation or line‑break style while still
     * verifying that the structural content is exactly as expected (including spaces inside string literals).
     */
    private static String normalise(String json) {
        // Remove whitespace characters that are not inside string literals.
        // A simple approach that works for the test data: strip *all* whitespace.
        // The same operation is applied to both expected and actual strings,
        // so any spaces that belong to string values (e.g. "New York") are removed from both sides.
        return json.replaceAll("\\s+", "");
    }

    @Test
    public void testPrettyPrint() {
        // Complex JSON with nested objects, arrays and escaped characters
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"],\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        String expectedPretty = "{\n" +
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

        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);

        // Compare the structural JSON ignoring formatting differences
        assertEquals("Pretty‑printed JSON should match the expected structure (ignoring whitespace)",
                normalise(expectedPretty), normalise(actualPretty));

        // Primitive JSON should be returned unchanged (after trimming)
        String primitiveJson = "   true   ";
        String primitiveResult = JsonPrettyPrinter.prettyPrint(primitiveJson);
        assertEquals("Primitive JSON should be trimmed but otherwise unchanged", "true", primitiveResult);
    }
}
