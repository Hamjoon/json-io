package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // Expected pretty‑printed output (using 2‑space indentation and LF line endings)
        // Note: JsonPrettyPrinter does not insert a space after the colon.
        String expectedPretty = "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"cars\":[\n" +
                "    \"Ford\",\n" +
                "    \"BMW\",\n" +
                "    \"Fiat\"\n" +
                "  ]\n" +
                "}";

        // Exercise the method under test
        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);

        // Verify the result matches the expected pretty‑printed JSON
        assertEquals("The pretty‑printed JSON does not match the expected format.", expectedPretty, actualPretty);
    }
}
