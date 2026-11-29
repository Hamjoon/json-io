package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // Simple primitive should be returned unchanged (trimmed)
        assertEquals("123", JsonPrettyPrinter.prettyPrint("  123  "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // Complex JSON structure
        String compactJson = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";
        String expectedPretty =
                "{\n" +
                "    \"name\":\"John\",\n" +
                "    \"age\":30,\n" +
                "    \"cars\":[\n" +
                "        \"Ford\",\n" +
                "        \"BMW\",\n" +
                "        \"Fiat\"\n" +
                "    ]\n" +
                "}";

        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);
        assertEquals(expectedPretty, actualPretty);
    }
}
