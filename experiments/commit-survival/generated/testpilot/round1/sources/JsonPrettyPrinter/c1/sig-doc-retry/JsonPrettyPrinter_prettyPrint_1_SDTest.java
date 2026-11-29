package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDTest {

    @Test
    public void testPrettyPrint() {
        // compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // invoke the method under test
        String pretty = JsonPrettyPrinter.prettyPrint(compact);

        // build the expected pretty‑printed JSON using the platform line separator
        String ls = System.lineSeparator();
        String expected = "{" + ls +
                "  \"name\":[\"John\"," + ls +
                "  \"age\":30," + ls +
                "  \"cars\":[ " + ls +   // note: a space after '[' is not added by the printer; keep it for readability
                "    \"Ford\"," + ls +
                "    \"BMW\"," + ls +
                "    \"Fiat\"" + ls +
                "  ]" + ls +
                "}";

        // verify that the output matches the expected format exactly
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, pretty);
    }
}
