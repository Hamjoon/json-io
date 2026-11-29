package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"],\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // Expected pretty‑printed output (2‑space indentation, no extra spaces after ':' or ',')
        String expectedPretty = "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"cars\":[\n" +
                "    \"Ford\",\n" +
                "    \"BMW\",\n" +
                "    \"Fiat\"\n" +
                "  ],\n" +
                "  \"address\":{\n" +
                "    \"city\":\"New York\",\n" +
                "    \"zip\":\"10001\"\n" +
                "  }\n" +
                "}";

        // Verify normal pretty‑printing
        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);
        assertEquals("Pretty‑printed JSON does not match expected format", expectedPretty, actualPretty);

        // Verify handling of null and empty strings
        assertNull("prettyPrint(null) should return null", JsonPrettyPrinter.prettyPrint(null));
        assertEquals("prettyPrint(\"\") should return empty string", "", JsonPrettyPrinter.prettyPrint(""));
    }
}
