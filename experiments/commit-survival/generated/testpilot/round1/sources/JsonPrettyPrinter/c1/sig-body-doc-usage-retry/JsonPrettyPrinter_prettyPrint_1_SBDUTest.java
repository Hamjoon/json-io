package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON with objects and arrays
        String compact = "{\"a\":1,\"b\":[2,3]}";
        // JsonPrettyPrinter uses a 2‑space indentation level
        String expected = "{\n" +
                          "  \"a\":1,\n" +
                          "  \"b\":[\n" +
                          "    2,\n" +
                          "    3\n" +
                          "  ]\n" +
                          "}";
        String pretty = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("Pretty‑printed JSON does not match expected formatting", expected, pretty);

        // Primitive JSON should be returned unchanged (after trimming)
        assertEquals("Primitive true should be unchanged", "true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("Primitive number should be unchanged", "12345", JsonPrettyPrinter.prettyPrint("  12345  "));

        // Null and empty inputs should be returned as‑is
        assertNull("Null input should return null", JsonPrettyPrinter.prettyPrint(null));
        assertEquals("Empty string should be returned unchanged", "", JsonPrettyPrinter.prettyPrint(""));
    }
}
