package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBDTest {

    @Test
    public void testFormatJson() {
        // A minified JSON string that we will format.
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // The expected pretty‑printed JSON is produced by the JsonPrettyPrinter directly.
        String expected = JsonPrettyPrinter.prettyPrint(minified);

        // The method under test should produce the same result.
        String actual = JsonIo.formatJson(minified);

        // Verify that the formatted output matches the expected pretty‑printed JSON.
        assertEquals("JsonIo.formatJson should delegate to JsonPrettyPrinter.prettyPrint and produce identical output",
                     expected, actual);
    }
}
