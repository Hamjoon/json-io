package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

    @Test
    public void testPrettyPrint() {
        // ----- Test pretty‑printing of a complex JSON structure -----
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[{\"model\":\"Ford\",\"mpg\":25.5},{\"model\":\"BMW\",\"mpg\":27.3}],\"active\":true}";
        String expected =
                "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"cars\":[\n" +
                "    {\n" +
                "      \"model\":\"Ford\",\n" +
                "      \"mpg\":25.5\n" +
                "    },\n" +
                "    {\n" +
                "      \"model\":\"BMW\",\n" +
                "      \"mpg\":27.3\n" +
                "    }\n" +
                "  ],\n" +
                "  \"active\":true\n" +
                "}";
        String pretty = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("Pretty‑printed JSON does not match the expected format", expected, pretty);

        // ----- Test that primitives are returned unchanged (trimmed) -----
        assertEquals("null primitive should be unchanged", "null", JsonPrettyPrinter.prettyPrint("null"));
        assertEquals("numeric primitive should be trimmed", "123", JsonPrettyPrinter.prettyPrint("  123  "));
        assertEquals("boolean primitive should be unchanged", "true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("empty string should be returned as‑is", "", JsonPrettyPrinter.prettyPrint(""));

        // ----- Test that a JSON string consisting only of whitespace is returned unchanged -----
        // JsonPrettyPrinter trims whitespace-only input to an empty string, so we expect "".
        assertEquals("Whitespace‑only string should be returned unchanged", "", JsonPrettyPrinter.prettyPrint("   "));
    }
}
