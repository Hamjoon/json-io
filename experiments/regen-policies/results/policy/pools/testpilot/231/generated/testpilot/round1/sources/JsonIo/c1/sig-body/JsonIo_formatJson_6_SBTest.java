package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBTest {

    @Test
    public void testFormatJson() {
        // Test pretty‑printing of a compact JSON string
        String compact = "{\"a\":1,\"b\":[2,3]}";
        String pretty = JsonIo.formatJson(compact);

        String ls = System.lineSeparator();
        String expected = "{" + ls +
                "  \"a\" : 1," + ls +
                "  \"b\" : [" + ls +
                "    2," + ls +
                "    3" + ls +
                "  ]" + ls +
                "}";

        assertEquals("The JSON should be pretty‑printed with proper indentation and line breaks",
                expected, pretty);

        // Test handling of a null input (should return null)
        assertNull("formatJson(null) should return null", JsonIo.formatJson(null));
    }
}
