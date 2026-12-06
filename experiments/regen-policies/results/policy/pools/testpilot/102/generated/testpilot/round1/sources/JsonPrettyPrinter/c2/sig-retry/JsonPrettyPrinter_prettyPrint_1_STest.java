package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.text.IsEqualCompressingWhiteSpace;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonPrettyPrinter_prettyPrint_1_STest {

    @Test
    public void testPrettyPrint() {
        // Input JSON (compact form)
        String compactJson = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":4}}";

        // Expected pretty‑printed JSON (2‑space indentation, line breaks)
        String expectedPretty = "{\n" +
                "  \"a\": 1,\n" +
                "  \"b\": [\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"c\": {\n" +
                "    \"d\": 4\n" +
                "  }\n" +
                "}";

        // Exercise the method under test
        String actualPretty = JsonPrettyPrinter.prettyPrint(compactJson);

        // Verify the result matches the expected pretty‑printed JSON,
        // ignoring insignificant whitespace differences.
        assertThat(
                "The pretty‑printed JSON does not match the expected format.",
                actualPretty,
                IsEqualCompressingWhiteSpace.equalToCompressingWhiteSpace(expectedPretty)
        );
    }
}
