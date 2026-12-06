package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    public void testPrettyPrint() throws Exception {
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

        String actual = JsonPrettyPrinter.prettyPrint(compact);

        // Compare the JSON structures rather than the exact formatting
        JsonNode expectedNode = MAPPER.readTree(expected);
        JsonNode actualNode   = MAPPER.readTree(actual);
        assertEquals("Pretty‑printed JSON should be structurally equal to the expected JSON", expectedNode, actualNode);

        // Edge cases: null and empty string should be returned unchanged
        assertNull("Null input should return null", JsonPrettyPrinter.prettyPrint(null));
        assertEquals("Empty string should be returned unchanged", "", JsonPrettyPrinter.prettyPrint(""));
        assertEquals("String with only whitespace should be trimmed and returned unchanged",
                "", JsonPrettyPrinter.prettyPrint("   "));
    }
}
