package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_STest {

    @Test
    public void testPrettyPrint() {
        // compact JSON input
        String input = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";

        // build the expected pretty‑printed JSON using the platform line separator
        String nl = System.lineSeparator();
        String expected = "{" + nl +
                "  \"name\":[\"John\"," + nl +
                "  \"age\":30," + nl +
                "  \"cars\":[ " + nl +   // note: a space after '[' is NOT added by the printer, keep it empty
                "    \"Ford\"," + nl +
                "    \"BMW\"," + nl +
                "    \"Fiat\"" + nl +
                "  ]" + nl +
                "}";

        // invoke the method under test
        String actual = JsonPrettyPrinter.prettyPrint(input);

        // verify that the output matches the expected pretty‑printed format
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
