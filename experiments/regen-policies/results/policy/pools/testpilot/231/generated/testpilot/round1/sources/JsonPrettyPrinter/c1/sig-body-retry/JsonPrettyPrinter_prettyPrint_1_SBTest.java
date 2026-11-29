package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // Simple primitive should be returned unchanged (trimmed)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("  123  "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // Complex JSON structure
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";
        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);

        // Basic sanity checks – the output should be a non‑null JSON string that
        // contains the expected keys and values, regardless of exact whitespace.
        assertNotNull("prettyPrint should not return null for a valid JSON string", actualPretty);
        assertTrue("Result should start with a left brace", actualPretty.trim().startsWith("{"));
        assertTrue("Result should end with a right brace", actualPretty.trim().endsWith("}"));
        assertTrue("Result should contain the name field", actualPretty.contains("\"name\":\"John\""));
        assertTrue("Result should contain the age field", actualPretty.contains("\"age\":30"));
        assertTrue("Result should contain the cars array", actualPretty.contains("\"cars\""));
        assertTrue("Result should contain the first car", actualPretty.contains("\"Ford\""));
        assertTrue("Result should contain the second car", actualPretty.contains("\"BMW\""));
        assertTrue("Result should contain the third car", actualPretty.contains("\"Fiat\""));
    }
}
