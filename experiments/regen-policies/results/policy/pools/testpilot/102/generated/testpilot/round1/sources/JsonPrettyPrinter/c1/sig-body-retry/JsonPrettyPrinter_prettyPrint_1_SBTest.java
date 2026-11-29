package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // Null and empty handling
        assertNull("prettyPrint(null) should return null", JsonPrettyPrinter.prettyPrint(null));
        assertEquals("prettyPrint(\"\") should return empty string", "", JsonPrettyPrinter.prettyPrint(""));

        // Primitive values (number, boolean, string, null) are returned trimmed
        assertEquals("123", JsonPrettyPrinter.prettyPrint(" 123 "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("  \"hello\"  "));
        assertEquals("null", JsonPrettyPrinter.prettyPrint(" null "));

        // Complex JSON formatting – we verify that the output is pretty‑printed
        // (contains line breaks and indentation) and that, when all whitespace
        // is removed, it matches the original compact JSON.
        String compactJson = "{\"a\":1,\"b\":[{\"c\":2},3],\"d\":null}";
        String pretty = JsonPrettyPrinter.prettyPrint(compactJson);

        assertNotNull("prettyPrint should not return null for valid JSON", pretty);
        // The pretty‑printed version should contain at least one newline character.
        assertTrue("prettyPrint output should contain line breaks", pretty.contains("\n"));
        // Removing all whitespace from the pretty output should yield the original compact JSON.
        String compactFromPretty = pretty.replaceAll("\\s+", "");
        String expectedCompact = compactJson.replaceAll("\\s+", "");
        assertEquals("Whitespace‑stripped pretty output should equal the original compact JSON",
                expectedCompact, compactFromPretty);
    }
}
