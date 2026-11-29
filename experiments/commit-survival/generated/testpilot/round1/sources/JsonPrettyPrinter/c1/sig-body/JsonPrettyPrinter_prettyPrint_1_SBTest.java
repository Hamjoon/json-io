package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonPrettyPrinter_prettyPrint_1_SBTest {

    @Test
    public void testPrettyPrint() {
        // 1. null input should return null
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // 2. empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // 3. primitive values (number, boolean, string, null) are returned trimmed
        assertEquals("42", JsonPrettyPrinter.prettyPrint("  42  "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("\ttrue\n"));
        assertEquals("\"text\"", JsonPrettyPrinter.prettyPrint(" \"text\" "));

        // 4. complex JSON pretty‑printing
        String minified = "{\"name\":\"John\",\"age\":30,\"married\":true,"
                + "\"children\":[\"Anna\",\"Bob\"],"
                + "\"address\":{\"city\":\"New York\",\"zip\":\"10001\"},"
                + "\"quote\":\"He said, \\\"Hello!\\\"\"}";

        String expected = "{\n"
                + "  \"name\":\"John\",\n"
                + "  \"age\":30,\n"
                + "  \"married\":true,\n"
                + "  \"children\":[\n"
                + "    \"Anna\",\n"
                + "    \"Bob\"\n"
                + "  ],\n"
                + "  \"address\":{\n"
                + "    \"city\":\"New York\",\n"
                + "    \"zip\":\"10001\"\n"
                + "  },\n"
                + "  \"quote\":\"He said, \\\"Hello!\\\"\"\n"
                + "}";

        String pretty = JsonPrettyPrinter.prettyPrint(minified);
        // Exact match of the whole formatted string
        assertEquals(expected, pretty);

        // Additional sanity checks using Hamcrest matchers
        assertThat(pretty, Matchers.containsString("\n  \"name\":\"John\""));
        assertThat(pretty, Matchers.containsString("\n  \"children\":[\n    \"Anna\""));
        assertThat(pretty, Matchers.endsWith("}\n"));
    }
}
