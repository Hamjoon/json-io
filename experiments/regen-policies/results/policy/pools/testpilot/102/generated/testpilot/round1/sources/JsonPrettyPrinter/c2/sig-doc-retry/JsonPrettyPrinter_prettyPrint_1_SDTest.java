package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // Expected pretty‑printed output (2‑space indentation, LF line endings)
        // JsonPrettyPrinter does not insert spaces after colons or commas.
        String expected =
                "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"cars\":[\n" +
                "    \"Ford\",\n" +
                "    \"BMW\",\n" +
                "    \"Fiat\"\n" +
                "  ]\n" +
                "}";

        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
