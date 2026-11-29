package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SDTest {

    @Test
    public void testFormatJson() {
        // A compact JSON string that we expect to be pretty‑printed with 2‑space indentation.
        String compactJson = "{\"name\":\"John\",\"age\":30,\"skills\":[\"Java\",\"Python\"]}";

        // The format produced by JsonIo.formatJson (default JsonPrettyPrinter settings).
        // JsonIo does not insert a space after the colon, but it does insert a space after commas.
        String expectedPretty = "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"skills\":[\n" +
                "    \"Java\",\n" +
                "    \"Python\"\n" +
                "  ]\n" +
                "}";

        String actualPretty = JsonIo.formatJson(compactJson);

        assertEquals("The JSON should be formatted with proper indentation and line breaks",
                expectedPretty, actualPretty);
    }
}
