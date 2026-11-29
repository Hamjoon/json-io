package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SDTest {

    @Test
    public void testFormatJson() {
        // Compact JSON input
        String compact = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"},\"phones\":[\"123\",\"456\"]}";

        // Expected pretty‑printed JSON (2‑space indentation, line‑feeds) matching the actual output of JsonIo.formatJson
        String expected = "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"address\":{\n" +
                "    \"city\":\"NY\",\n" +
                "    \"zip\":\"10001\"\n" +
                "  },\n" +
                "  \"phones\":[\n" +
                "    \"123\",\n" +
                "    \"456\"\n" +
                "  ]\n" +
                "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(compact);

        // Verify the output matches the expected pretty‑printed JSON
        assertEquals("The JSON should be formatted with proper indentation and line breaks", expected, actual);
    }
}
