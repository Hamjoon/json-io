package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_STest {

    @Test
    public void testFormatJson() {
        // Input JSON without any whitespace
        String input = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"e\"}}";

        // Format the JSON using the library under test
        String actual = JsonIo.formatJson(input);

        // Parse both the original and the formatted JSON back into Java objects.
        // Comparing the objects (rather than the raw strings) makes the test
        // independent of the exact whitespace/indentation choices of the formatter.
        Object expectedObj = JsonIo.deserialize(input);
        Object actualObj   = JsonIo.deserialize(actual);

        assertEquals("Formatted JSON should represent the same structure as the original",
                     expectedObj, actualObj);
    }
}
