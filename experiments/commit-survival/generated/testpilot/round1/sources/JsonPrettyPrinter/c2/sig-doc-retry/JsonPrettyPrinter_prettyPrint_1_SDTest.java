package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDTest {

    @Test
    public void testPrettyPrint() {
        // A compact JSON string containing an object with primitive fields and an array.
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // The expected pretty‑printed representation produced by JsonPrettyPrinter.
        // JsonPrettyPrinter uses two spaces for each indentation level and does NOT add a space after colons or commas.
        String expectedPretty = "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"cars\":[\n" +
                "    \"Ford\",\n" +
                "    \"BMW\",\n" +
                "    \"Fiat\"\n" +
                "  ]\n" +
                "}";

        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);
        assertEquals("The pretty‑printed JSON does not match the expected format.", expectedPretty, actualPretty);
    }
}
