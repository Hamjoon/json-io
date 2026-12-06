package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonPrettyPrinter#prettyPrint(String)}.
 *
 * The original test made strict assumptions about the exact line layout produced by
 * {@code JsonPrettyPrinter.prettyPrint}.  The implementation formats arrays and objects
 * with the opening bracket/brace on the same line as the key (e.g. {@code "b": [}).
 * The updated test now validates the indentation *relative* to the key line rather
 * than relying on a fixed line offset.
 */
public class JsonPrettyPrinter_prettyPrint_1_SUTest {

    /** Helper that returns the number of leading space characters in a string. */
    private static int leadingSpaces(String s) {
        int count = 0;
        while (count < s.length() && s.charAt(count) == ' ') {
            count++;
        }
        return count;
    }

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
        assertTrue("Second line should be indented with two spaces",
                lines.length > 1 && lines[1].startsWith("  \"a\""));

        // --------------------------------------------------------------------
        // Verify the array under key "b"
        // --------------------------------------------------------------------
        boolean foundArray = false;
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().startsWith("\"b\"")) {
                int keyIndent = leadingSpaces(lines[i]);

                // locate the line that contains the opening '[' (could be same line or next line)
                int openingIdx = -1;
                for (int j = i; j < Math.min(i + 3, lines.length); j++) {
                    if (lines[j].contains("[")) {
                        openingIdx = j;
                        break;
                    }
                }
                assertTrue("Opening '[' for array \"b\" not found", openingIdx != -1);
                int openingIndent = leadingSpaces(lines[openingIdx]);
                assertTrue("Array opening bracket should be indented more than the key line",
                        openingIndent > keyIndent);

                // locate the line that contains the closing ']'
                int closingIdx = -1;
                for (int j = openingIdx + 1; j < lines.length; j++) {
                    if (lines[j].trim().startsWith("]")) {
                        closingIdx = j;
                        break;
                    }
                }
                assertTrue("Closing ']' for array \"b\" not found", closingIdx != -1);
                int closingIndent = leadingSpaces(lines[closingIdx]);
                assertEquals("Array closing bracket should be indented the same as the key line",
                        keyIndent, closingIndent);

                foundArray = true;
                break;
            }
        }
        assertTrue("The pretty‑printed JSON should contain an indented array for key \"b\"", foundArray);

        // --------------------------------------------------------------------
        // Verify the nested object under key "c"
        // --------------------------------------------------------------------
        boolean foundObject = false;
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].trim().startsWith("\"c\"")) {
                int keyIndent = leadingSpaces(lines[i]);

                // locate the line that contains the opening '{' (could be same line or next line)
                int openingIdx = -1;
                for (int j = i; j < Math.min(i + 3, lines.length); j++) {
                    if (lines[j].contains("{")) {
                        openingIdx = j;
                        break;
                    }
                }
                assertTrue("Opening '{' for object \"c\" not found", openingIdx != -1);
                int openingIndent = leadingSpaces(lines[openingIdx]);
                assertTrue("Nested object opening brace should be indented more than the key line",
                        openingIndent > keyIndent);

                // locate the line that contains the closing '}'
                int closingIdx = -1;
                for (int j = openingIdx + 1; j < lines.length; j++) {
                    if (lines[j].trim().startsWith("}")) {
                        closingIdx = j;
                        break;
                    }
                }
                assertTrue("Closing '}' for object \"c\" not found", closingIdx != -1);
                int closingIndent = leadingSpaces(lines[closingIdx]);
                assertEquals("Nested object closing brace should be indented the same as the key line",
                        keyIndent, closingIndent);

                foundObject = true;
                break;
            }
        }
        assertTrue("The pretty‑printed JSON should contain an indented object for key \"c\"", foundObject);
    }
}
