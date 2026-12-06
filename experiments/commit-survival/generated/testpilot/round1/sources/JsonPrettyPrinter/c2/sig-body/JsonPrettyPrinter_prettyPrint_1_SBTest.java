package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";
        // Expected pretty‑printed output (2‑space indentation, no space after colon)
        String expected = "{\n" +
                          "  \"name\":\"John\",\n" +
                          "  \"age\":30,\n" +
                          "  \"cars\":[\n" +
                          "    \"Ford\",\n" +
                          "    \"BMW\",\n" +
                          "    \"Fiat\"\n" +
                          "  ]\n" +
                          "}";

        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));

        // Primitive value should be returned unchanged (trimmed)
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("null", JsonPrettyPrinter.prettyPrint(" null "));

        // Null and empty strings should be returned as‑is
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }
}
