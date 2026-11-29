package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDUTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // Expected pretty‑printed output (2‑space indentation, LF line endings)
        // Note: JsonPrettyPrinter does not insert a space after the colon.
        String expected = "{\n" +
                          "  \"name\":\"John\",\n" +
                          "  \"age\":30,\n" +
                          "  \"cars\":[\n" +
                          "    \"Ford\",\n" +
                          "    \"BMW\",\n" +
                          "    \"Fiat\"\n" +
                          "  ]\n" +
                          "}";

        // Exercise the method under test
        String actual = JsonPrettyPrinter.prettyPrint(compact);

        // Verify the pretty‑printed JSON matches the expectation
        assertEquals("The pretty‑printed JSON should match the expected format.", expected, actual);
    }
}
