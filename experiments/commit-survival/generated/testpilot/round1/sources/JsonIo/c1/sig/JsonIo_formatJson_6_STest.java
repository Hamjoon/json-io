package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_STest {

    @Test
    public void testFormatJson() {
        // A compact JSON string without any whitespace
        String compactJson = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"text\"}}";

        // Expected pretty‑printed JSON using the library's pretty printer directly
        String expectedPretty = JsonPrettyPrinter.prettyPrint(compactJson);

        // The method under test
        String actualPretty = JsonIo.formatJson(compactJson);

        // Verify that formatJson produces the same pretty‑printed output
        assertEquals("JsonIo.formatJson should produce the same pretty‑printed JSON as JsonPrettyPrinter",
                     expectedPretty, actualPretty);

        // Additional sanity check: formatting an already pretty‑printed string should be idempotent
        String reFormatted = JsonIo.formatJson(actualPretty);
        assertEquals("Formatting an already formatted JSON should be idempotent",
                     expectedPretty, reFormatted);
    }
}
