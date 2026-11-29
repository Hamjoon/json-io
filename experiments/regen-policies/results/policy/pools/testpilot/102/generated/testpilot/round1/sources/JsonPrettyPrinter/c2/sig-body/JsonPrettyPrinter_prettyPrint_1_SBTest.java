package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // 1. Complex JSON object – verify proper indentation and new‑lines
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";
        String expected = "{\n" +
                          "  \"name\":\"John\",\n" +
                          "  \"age\":30,\n" +
                          "  \"cars\":[\n" +
                          "    \"Ford\",\n" +
                          "    \"BMW\",\n" +
                          "    \"Fiat\"\n" +
                          "  ]\n" +
                          "}";
        assertEquals("Pretty‑printed JSON does not match expected format", expected,
                     JsonPrettyPrinter.prettyPrint(compact));

        // 2. Primitive value – should be returned unchanged (trimmed)
        assertEquals("Primitive true should be unchanged", "true",
                     JsonPrettyPrinter.prettyPrint("true"));

        // 3. Null input – should return null
        assertNull("Null input should return null", JsonPrettyPrinter.prettyPrint(null));

        // 4. Empty string – should return empty string
        assertEquals("Empty string should be returned unchanged", "",
                     JsonPrettyPrinter.prettyPrint(""));
    }
}
