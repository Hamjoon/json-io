package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SBDTest {

    @Test
    public void testFormatJson() {
        // Minified JSON input
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // Expected pretty‑printed JSON (2‑space indentation, system line separator)
        String nl = System.lineSeparator();
        String expected = "{" + nl
                + "  \"name\": \"John\"," + nl
                + "  \"age\": 30," + nl
                + "  \"address\": {" + nl
                + "    \"city\": \"New York\"," + nl
                + "    \"zip\": \"10001\"" + nl
                + "  }" + nl
                + "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(minified);

        // Verify that the output matches the expected pretty format
        assertEquals("The formatted JSON does not match the expected pretty‑printed output.", expected, actual);
    }
}
