package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonPrettyPrinter#prettyPrint(String)}.
 */
public class JsonPrettyPrinter_prettyPrint_1_SBUTest {

    @Test
    public void testPrettyPrint() {
        // ----- 1. Complex JSON structure -------------------------------------------------
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"],\"address\":{\"city\":\"New York\",\"zip\":\"10001\"}}";

        String pretty = JsonPrettyPrinter.prettyPrint(compact);

        // Basic structural checks
        assertThat(pretty, Matchers.startsWith("{"));
        assertThat(pretty, Matchers.endsWith("}"));
        assertThat(pretty, Matchers.containsString("\n"));
        assertThat(pretty, Matchers.containsString("\n  \"name\""));
        assertThat(pretty, Matchers.containsString("\n  \"age\""));
        assertThat(pretty, Matchers.containsString("\n  \"cars\""));
        assertThat(pretty, Matchers.containsString("\n    \"Ford\""));
        assertThat(pretty, Matchers.containsString("\n    \"BMW\""));
        assertThat(pretty, Matchers.containsString("\n    \"Fiat\""));
        assertThat(pretty, Matchers.containsString("\n  \"address\""));
        assertThat(pretty, Matchers.containsString("\n    \"city\""));
        assertThat(pretty, Matchers.containsString("\n    \"zip\""));

        // Ensure commas are followed by a newline (except the last element in an array/object)
        assertThat(pretty, Matchers.containsString("\",\n"));
        // Ensure closing brackets/braces are on their own line (unless they close an empty container)
        assertThat(pretty, Matchers.containsString("\n  }"));
        assertThat(pretty, Matchers.containsString("\n]"));

        // ----- 2. Primitive values -------------------------------------------------------
        assertEquals("true", JsonPrettyPrinter.prettyPrint(" true "));
        assertEquals("12345", JsonPrettyPrinter.prettyPrint("\n12345\t"));
        assertEquals("\"simple string\"", JsonPrettyPrinter.prettyPrint("  \"simple string\"  "));
        assertEquals("null", JsonPrettyPrinter.prettyPrint(" null "));

        // ----- 3. Empty / null input ----------------------------------------------------
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));
        assertNull(JsonPrettyPrinter.prettyPrint(null));
    }
}
