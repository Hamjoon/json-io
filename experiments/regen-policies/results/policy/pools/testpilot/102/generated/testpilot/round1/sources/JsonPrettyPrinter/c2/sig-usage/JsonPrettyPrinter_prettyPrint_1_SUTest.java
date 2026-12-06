package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SUTest {

    @Test
    public void testPrettyPrint() {
        // compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3]}";

        // expected pretty‑printed JSON (2‑space indentation, space before/after colon)
        String nl = System.lineSeparator();
        String expected = "{" + nl +
                "  \"a\" : 1," + nl +
                "  \"b\" : [" + nl +
                "    2," + nl +
                "    3" + nl +
                "  ]" + nl +
                "}";

        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
