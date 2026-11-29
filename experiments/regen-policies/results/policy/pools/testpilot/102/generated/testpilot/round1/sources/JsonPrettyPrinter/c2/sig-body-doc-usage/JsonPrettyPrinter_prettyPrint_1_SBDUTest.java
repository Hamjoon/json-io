package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // null input should be returned as null
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // primitive values should be returned unchanged (after trimming)
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("123", JsonPrettyPrinter.prettyPrint("  123  "));

        // simple object with nested array
        String compact = "{\"a\":1,\"b\":[2,3]}";
        String expected = "{\n" +
                          "    \"a\":1,\n" +
                          "    \"b\":[\n" +
                          "        2,\n" +
                          "        3\n" +
                          "    ]\n" +
                          "}";
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));

        // object containing a string with escaped quotes – ensure escaping is preserved
        String compactEscaped = "{\"msg\":\"He said \\\"Hello\\\"\"}";
        String expectedEscaped = "{\n" +
                                 "    \"msg\":\"He said \\\"Hello\\\"\"\n" +
                                 "}";
        assertEquals(expectedEscaped, JsonPrettyPrinter.prettyPrint(compactEscaped));
    }
}
