package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBDTest {

    @Test
    public void testFormatJson() {
        // A compact JSON string without any whitespace
        String compactJson = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"},\"phones\":[\"123-4567\",\"987-6543\"]}";

        // Expected pretty‑printed JSON using the library's pretty printer directly
        String expectedPretty = JsonPrettyPrinter.prettyPrint(compactJson);

        // The method under test should produce the same output
        String actualPretty = JsonIo.formatJson(compactJson);

        assertEquals("The formatted JSON should match the pretty‑printed version", expectedPretty, actualPretty);
    }
}
