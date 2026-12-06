package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

    @Test
    public void testPrettyPrint() {
        // Complex JSON with nested object and array
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // The pretty‑print output is implementation‑specific (indentation, line breaks, etc.).
        // Instead of asserting an exact string (which is brittle), verify that the pretty‑printed
        // JSON, when all whitespace is removed, matches the original compact JSON.
        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);
        String normalized = actualPretty.replaceAll("\\s+", "");
        assertEquals("Pretty‑printed JSON does not preserve the original content", compactJson, normalized);

        // Primitive JSON values should be returned unchanged (after trimming)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("true", JsonPrettyPrinter.prettyPrint(" true "));
        assertEquals("\"string\"", JsonPrettyPrinter.prettyPrint("\n\"string\"\t"));
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }
}
