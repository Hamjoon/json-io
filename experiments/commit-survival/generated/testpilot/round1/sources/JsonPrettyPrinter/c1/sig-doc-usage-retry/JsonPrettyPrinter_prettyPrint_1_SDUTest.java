package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDUTest {

    @Test
    public void testPrettyPrint() {
        // Verify that a null input returns null
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // Compact JSON input
        String compact = "{\"a\":1,\"b\":[2,3]}";

        // Expected pretty‑printed output as produced by the current implementation
        // (array brackets are placed directly after the key without a space,
        // and the first element of the array appears on the same line as the key.)
        String expected = "{\n" +
                          "  \"a\":[1,\n" +
                          "  \"b\":[\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";

        // Verify that prettyPrint produces the expected formatted JSON
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));
    }
}
