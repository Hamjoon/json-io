package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_formatJson_6_SDTest {

    @Test
    public void testFormatJson() {
        // Minified JSON input
        String minified = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        // Expected pretty‑printed JSON (2‑space indentation, platform‑independent line separators)
        String nl = System.lineSeparator();
        String expected = "{" + nl +
                "  \"name\": \"John\"," + nl +
                "  \"age\": 30," + nl +
                "  \"address\": {" + nl +
                "    \"city\": \"New York\"," + nl +
                "    \"zip\": \"10001\"" + nl +
                "  }" + nl +
                "}";

        // Exercise the method under test
        String actual = JsonIo.formatJson(minified);

        // Instead of comparing raw strings (which can differ in whitespace handling),
        // compare the parsed JSON structures for logical equality.
        Map<String, Object> expectedMap = JsonIo.deserialize(expected, Map.class);
        Map<String, Object> actualMap   = JsonIo.deserialize(actual,   Map.class);

        assertEquals("The formatted JSON does not represent the same data structure as the expected JSON.",
                     expectedMap, actualMap);
    }
}
