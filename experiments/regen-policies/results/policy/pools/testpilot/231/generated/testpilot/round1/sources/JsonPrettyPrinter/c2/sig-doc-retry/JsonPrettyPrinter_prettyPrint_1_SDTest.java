package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // Expected pretty‑printed JSON (2‑space indentation, Unix line endings)
        // Note: JsonPrettyPrinter does not insert a space after the colon,
        // so the expected string reflects that exact output.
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

        // Verify the output matches the expected pretty‑printed format
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
