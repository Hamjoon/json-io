package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class JsonPrettyPrinter_prettyPrint_1_SBDTest {

    @Test
    public void testPrettyPrint() {
        // Simple compact JSON with nested objects and arrays
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"],\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        String expected =
                "{\n" +
                "  \"name\":\"John\",\n" +
                "  \"age\":30,\n" +
                "  \"cars\":[\n" +
                "    \"Ford\",\n" +
                "    \"BMW\",\n" +
                "    \"Fiat\"\n" +
                "  ],\n" +
                "  \"address\":{\n" +
                "    \"city\":\"New York\",\n" +
                "    \"zip\":\"10001\"\n" +
                "  }\n" +
                "}";

        String actual = JsonPrettyPrinter.prettyPrint(compact);
        assertThat(actual, equalTo(expected));

        // JSON containing escaped quotes inside a string – ensure they survive unchanged
        String escapedCompact = "{\"text\":\"He said \\\"Hello\\\"\",\"valid\":true}";
        String escapedExpected =
                "{\n" +
                "  \"text\":\"He said \\\"Hello\\\"\",\n" +
                "  \"valid\":true\n" +
                "}";

        String escapedActual = JsonPrettyPrinter.prettyPrint(escapedCompact);
        assertThat(escapedActual, equalTo(escapedExpected));

        // Edge cases: null, empty and primitive values should be returned unchanged
        assertNull(JsonPrettyPrinter.prettyPrint(null));
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
        assertEquals("42", JsonPrettyPrinter.prettyPrint("42"));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("\"string\"", JsonPrettyPrinter.prettyPrint("\"string\""));
    }
}
