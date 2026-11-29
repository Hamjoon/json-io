package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // 1. Primitive handling – should return the trimmed primitive unchanged
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
        assertEquals("true", JsonPrettyPrinter.prettyPrint(" true "));
        assertEquals("123", JsonPrettyPrinter.prettyPrint(" 123 "));

        // 2. Empty and null input – should be returned as‑is
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // 3. Complex JSON object – verify pretty‑printed structure and indentation
        String compact = "{\"a\":1,\"b\":[2,3]}";
        String expected = "{\n" +
                          "    \"a\":1,\n" +
                          "    \"b\":[\n" +
                          "        2,\n" +
                          "        3\n" +
                          "    ]\n" +
                          "}";
        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("Pretty‑printed JSON does not match expected format", expected, actual);

        // 4. Ensure strings with escaped quotes are preserved correctly
        String compactWithEscaped = "{\"msg\":\"He said \\\"Hello\\\"\",\"list\":[\"a\",\"b\"]}";
        String expectedEscaped = "{\n" +
                                 "    \"msg\":\"He said \\\"Hello\\\"\",\n" +
                                 "    \"list\":[\n" +
                                 "        \"a\",\n" +
                                 "        \"b\"\n" +
                                 "    ]\n" +
                                 "}";
        assertEquals("Escaped characters should be retained", expectedEscaped,
                     JsonPrettyPrinter.prettyPrint(compactWithEscaped));
    }
}
