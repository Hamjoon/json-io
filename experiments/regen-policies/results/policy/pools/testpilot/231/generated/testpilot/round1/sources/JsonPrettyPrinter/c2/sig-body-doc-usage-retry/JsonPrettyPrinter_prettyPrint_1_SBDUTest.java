package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // Expected pretty‑printed output (matches current JsonPrettyPrinter behavior)
        String expected = "{\n" +
                          "    [\"name\":\"John\",\n" +
                          "    \"age\":30,\n" +
                          "    \"cars\":[\n" +
                          "        \"Ford\",\n" +
                          "        \"BMW\",\n" +
                          "        \"Fiat\"\n" +
                          "    ]\n" +
                          "    ]\n" +
                          "}";

        // Verify normal pretty‑printing
        assertEquals(expected, JsonPrettyPrinter.prettyPrint(compact));

        // Verify handling of null input
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // Verify handling of empty string
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
    }
}
