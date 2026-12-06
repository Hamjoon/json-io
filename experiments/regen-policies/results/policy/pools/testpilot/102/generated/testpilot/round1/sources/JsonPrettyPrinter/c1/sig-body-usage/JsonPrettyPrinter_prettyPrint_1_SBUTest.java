package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

    @Test
    public void testPrettyPrint() {
        // Complex JSON with nested object and array
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";
        String expectedPretty = "{\n" +
                "    \"name\":\"John\",\n" +
                "    \"age\":30,\n" +
                "    \"cars\":[\n" +
                "        \"Ford\",\n" +
                "        \"BMW\",\n" +
                "        \"Fiat\"\n" +
                "    ]\n" +
                "}";

        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);
        assertEquals("Pretty‑printed JSON does not match expected formatting", expectedPretty, actualPretty);

        // Primitive JSON values should be returned unchanged (after trimming)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("123"));
        assertEquals("true", JsonPrettyPrinter.prettyPrint(" true "));
        assertEquals("\"string\"", JsonPrettyPrinter.prettyPrint("\n\"string\"\t"));
        assertEquals("null", JsonPrettyPrinter.prettyPrint("null"));
    }
}
