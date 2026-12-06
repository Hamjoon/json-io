package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SDUTest {

    @Test
    public void testPrettyPrint() {
        // Compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"},\"phones\":[\"123-4567\",\"987-6543\"]}";

        // Expected pretty‑printed output (2‑space indentation, LF line endings)
        // Note: JsonPrettyPrinter does **not** insert a space after a colon.
        String expected = "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"address\":{\n" +
                "    \"city\":\"NY\",\n" +
                "    \"zip\":\"10001\"\n" +
                "  },\n" +
                "  \"phones\":[\n" +
                "    \"123-4567\",\n" +
                "    \"987-6543\"\n" +
                "  ]\n" +
                "}";

        // Exercise the method under test
        String actual = JsonPrettyPrinter.prettyPrint(compact);

        // Verify the pretty‑printed JSON matches the expectation
        assertEquals("The pretty‑printed JSON does not match the expected format.", expected, actual);
    }
}
