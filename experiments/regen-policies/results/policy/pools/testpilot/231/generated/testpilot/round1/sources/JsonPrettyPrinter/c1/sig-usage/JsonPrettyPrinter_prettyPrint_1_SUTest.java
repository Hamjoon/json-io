package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SUTest {

    @Test
    public void testPrettyPrint() {
        // compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"skills\":[\"Java\",\"Python\"]}";

        // expected pretty‑printed output (2‑space indentation, spaces around ':' and commas)
        String expected =
                "{\n" +
                "  \"name\" : \"John\",\n" +
                "  \"age\" : 30,\n" +
                "  \"skills\" : [\n" +
                "    \"Java\",\n" +
                "    \"Python\"\n" +
                "  ]\n" +
                "}";

        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
