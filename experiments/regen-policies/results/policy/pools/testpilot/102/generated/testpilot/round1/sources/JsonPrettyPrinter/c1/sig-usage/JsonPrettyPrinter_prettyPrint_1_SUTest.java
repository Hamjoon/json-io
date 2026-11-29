package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonPrettyPrinter#prettyPrint(String)}.
 */
public class JsonPrettyPrinter_prettyPrint_1_SUTest {

    @Test
    public void testPrettyPrint() {
        // a compact JSON string
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":\"e\"}}";

        // invoke the method under test
        String pretty = JsonPrettyPrinter.prettyPrint(compact);

        // basic sanity checks
        assertNotNull("prettyPrint should not return null", pretty);
        assertThat("prettyPrint should introduce line breaks", pretty, Matchers.containsString("\n"));
        assertThat("prettyPrint should indent fields", pretty, Matchers.containsString("  \"a\""));
        assertThat("prettyPrint should not return the original compact string", pretty, Matchers.not(Matchers.equalTo(compact)));

        // remove all whitespace from the pretty output and compare to the original compact form
        String normalized = pretty.replaceAll("\\s+", "");
        assertEquals("Whitespace‑stripped pretty output must equal the original JSON", compact, normalized);
    }
}
