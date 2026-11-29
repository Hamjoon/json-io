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
        // a compact JSON string – no whitespace, no line‑breaks
        String compact = "{\"a\":1,\"b\":[2,3],\"c\":{\"d\":4}}";

        // invoke the method under test
        String pretty = JsonPrettyPrinter.prettyPrint(compact);

        // basic sanity checks
        assertNotNull("prettyPrint should never return null", pretty);
        assertNotEquals("prettyPrint should change the input when it is compact", compact, pretty);

        // the result must contain line‑breaks and indentation
        assertThat(pretty, Matchers.containsString("\n"));
        assertThat(pretty, Matchers.startsWith("{\n"));
        assertThat(pretty, Matchers.endsWith("\n}"));

        // split into lines to examine indentation
        String[] lines = pretty.split("\n");

        // line 1 is the opening brace, line 2 should be an indented key
        assertTrue("Second line should be indented with two spaces", lines.length > 1 && lines[1].startsWith("  \"a\""));

        // there must be an indented array block for key "b"
        boolean foundArray = false;
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().startsWith("\"b\"")) {
                // the next line should be the opening bracket of the array, indented further
                assertTrue("Array opening bracket should be indented", lines[i + 1].startsWith("    ["));
                // the closing bracket should be indented the same as the key line
                assertTrue("Array closing bracket should be indented", lines[i + 3].startsWith("    ]"));
                foundArray = true;
                break;
            }
        }
        assertTrue("The pretty‑printed JSON should contain an indented array for key \"b\"", foundArray);

        // there must be an indented object block for key "c"
        boolean foundObject = false;
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().startsWith("\"c\"")) {
                // the next line should be the opening brace of the nested object, indented further
                assertTrue("Nested object opening brace should be indented", lines[i + 1].startsWith("    {"));
                // the closing brace should be indented the same as the key line
                assertTrue("Nested object closing brace should be indented", lines[i + 3].startsWith("    }"));
                foundObject = true;
                break;
            }
        }
        assertTrue("The pretty‑printed JSON should contain an indented object for key \"c\"", foundObject);
    }
}
