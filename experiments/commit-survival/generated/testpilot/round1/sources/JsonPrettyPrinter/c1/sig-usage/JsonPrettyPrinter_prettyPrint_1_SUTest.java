package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SUTest {

    @Test
    public void testPrettyPrint() {
        // compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3]}";

        // expected pretty‑printed output (2‑space indentation, space before/after colon)
        String expected = "{\n" +
                          "  \"a\" : 1,\n" +
                          "  \"b\" : [\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";

        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
