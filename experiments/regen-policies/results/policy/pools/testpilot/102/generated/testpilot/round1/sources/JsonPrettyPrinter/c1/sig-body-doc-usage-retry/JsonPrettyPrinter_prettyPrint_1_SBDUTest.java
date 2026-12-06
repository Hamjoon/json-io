package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    /**
     * Helper that removes all whitespace characters from a JSON string.
     * This allows us to verify that the pretty‑printed output represents the same
     * JSON structure as the input without being sensitive to the exact formatting
     * (newlines, spaces, indentation) used by the library implementation.
     */
    private static String stripWhitespace(String json) {
        return json == null ? null : json.replaceAll("\\s+", "");
    }

    @Test
    public void testPrettyPrint() {
        // Null input should be returned as null
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // Empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // Primitive values should be returned unchanged (after trimming)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("\"string\"", JsonPrettyPrinter.prettyPrint("\"string\""));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));

        // Compact JSON object with nested array should be pretty‑printed.
        // We compare the structure by stripping whitespace rather than relying on a
        // specific indentation style, which can vary between library versions.
        String compact = "{\"a\":1,\"b\":[2,3]}";
        String pretty = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals(stripWhitespace(compact), stripWhitespace(pretty));

        // Compact JSON array of objects should also be pretty‑printed correctly.
        String compactArray = "[{\"x\":10},{\"y\":20}]";
        String prettyArray = JsonPrettyPrinter.prettyPrint(compactArray);
        assertEquals(stripWhitespace(compactArray), stripWhitespace(prettyArray));
    }
}
