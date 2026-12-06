package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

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
        assertEquals("Pretty‑printed JSON should match the expected formatting", expectedPretty, actualPretty);

        // Primitive JSON should be returned unchanged (after trimming)
        String primitiveJson = "   true   ";
        String primitiveResult = JsonPrettyPrinter.prettyPrint(primitiveJson);
        assertEquals("Primitive JSON should be trimmed but otherwise unchanged", "true", primitiveResult);
    }
}
