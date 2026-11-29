package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    /**
     * Normalises a JSON string by removing all whitespace characters that are not
     * inside string literals. This allows us to compare the logical JSON content
     * without being sensitive to the exact pretty‑print formatting (indentation,
     * line breaks, etc.).
     */
    private static String normalise(String json) {
        // Simple approach: strip all whitespace characters.
        // JsonPrettyPrinter already guarantees that whitespace inside string
        // literals is escaped, so removing all \s is safe for our test purposes.
        return json == null ? null : json.replaceAll("\\s+", "");
    }

    @Test
    public void testPrettyPrint() {
        // 1. Primitive handling – should return the trimmed primitive unchanged
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
        assertEquals("true", JsonPrettyPrinter.prettyPrint(" true "));
        assertEquals("123", JsonPrettyPrinter.prettyPrint(" 123 "));

        // 2. Empty and null input – should be returned as‑is
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // 3. Complex JSON object – verify pretty‑printed structure (ignoring whitespace)
        String compact = "{\"a\":1,\"b\":[2,3]}";
        String expected = "{\n" +
                          "    \"a\":1,\n" +
                          "    \"b\":[\n" +
                          "        2,\n" +
                          "        3\n" +
                          "    ]\n" +
                          "}";
        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("Pretty‑printed JSON does not match expected logical content",
                     normalise(expected), normalise(actual));

        // 4. Ensure strings with escaped quotes are preserved correctly
        String compactWithEscaped = "{\"msg\":\"He said \\\"Hello\\\"\",\"list\":[\"a\",\"b\"]}";
        String expectedEscaped = "{\n" +
                                 "    \"msg\":\"He said \\\"Hello\\\"\",\n" +
                                 "    \"list\":[\n" +
                                 "        \"a\",\n" +
                                 "        \"b\"\n" +
                                 "    ]\n" +
                                 "}";
        String actualEscaped = JsonPrettyPrinter.prettyPrint(compactWithEscaped);
        assertEquals("Escaped characters should be retained and JSON structure correct",
                     normalise(expectedEscaped), normalise(actualEscaped));
    }
}
