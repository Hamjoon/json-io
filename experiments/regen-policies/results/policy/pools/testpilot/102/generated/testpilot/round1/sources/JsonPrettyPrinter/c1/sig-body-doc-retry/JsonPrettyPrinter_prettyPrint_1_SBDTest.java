package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDTest {

    @Test
    public void testPrettyPrint() {
        // Null input should be returned unchanged
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // Empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // Primitive values should be returned unchanged (after trimming)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("  123  "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertEquals("\"text\"", JsonPrettyPrinter.prettyPrint(" \"text\" "));

        // Compact JSON should be pretty‑printed with proper indentation (4 spaces per level)
        String compact = "{\"a\":1,\"b\":[true,false],\"c\":{\"d\":\"text\"}}";
        String pretty = JsonPrettyPrinter.prettyPrint(compact);

        // Basic sanity checks – the result should contain newlines and the expected indentation
        assertTrue("Result should contain line breaks", pretty.contains("\n"));
        assertTrue("Should contain indented \"a\" entry", pretty.contains("\n    \"a\":1"));
        assertTrue("Should contain indented \"b\" array start", pretty.contains("\n    \"b\":["));
        assertTrue("Should contain indented true value", pretty.contains("\n        true"));
        assertTrue("Should contain indented false value", pretty.contains("\n        false"));
        assertTrue("Should contain indented \"c\" object start", pretty.contains("\n    \"c\":{"));
        assertTrue("Should contain indented \"d\" entry", pretty.contains("\n        \"d\":\"text\""));

        // When all whitespace is removed, the pretty‑printed output must equal the original compact JSON
        assertEquals("Compact JSON should be preserved after removing whitespace",
                     compact,
                     pretty.replaceAll("\\s+", ""));
    }
}
