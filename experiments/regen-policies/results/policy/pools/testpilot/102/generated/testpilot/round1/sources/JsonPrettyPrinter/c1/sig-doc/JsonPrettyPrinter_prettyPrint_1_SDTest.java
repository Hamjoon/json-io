package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonPrettyPrinter#prettyPrint(String)}.
 */
public class JsonPrettyPrinter_prettyPrint_1_SDTest {

    @Test
    public void testPrettyPrint() {
        // A compact JSON string with nested objects and arrays.
        String compact = "{\"name\":\"John\",\"age\":30,\"address\":{\"city\":\"NY\",\"zip\":\"10001\"},\"phones\":[\"123-4567\",\"987-6543\"]}";

        // Invoke the method under test.
        String pretty = JsonPrettyPrinter.prettyPrint(compact);

        // Basic sanity checks.
        assertNotNull("Result should not be null", pretty);
        assertFalse("Result should not be empty", pretty.isEmpty());

        // The pretty‑printed output should contain line breaks.
        assertThat(pretty, Matchers.containsString("\n"));

        // Verify indentation for top‑level fields (2 spaces).
        assertThat(pretty, Matchers.containsString("  \"name\""));
        assertThat(pretty, Matchers.containsString("  \"age\""));
        assertThat(pretty, Matchers.containsString("  \"address\""));
        assertThat(pretty, Matchers.containsString("  \"phones\""));

        // Verify deeper indentation for nested object fields (4 spaces).
        assertThat(pretty, Matchers.containsString("    \"city\""));
        assertThat(pretty, Matchers.containsString("    \"zip\""));

        // Verify indentation for array elements (4 spaces before each string).
        assertThat(pretty, Matchers.containsString("    \"123-4567\""));
        assertThat(pretty, Matchers.containsString("    \"987-6543\""));

        // The pretty‑printed JSON should still start with '{' and end with '}' (ignoring trailing whitespace).
        assertTrue("Should start with opening brace", pretty.trim().startsWith("{"));
        assertTrue("Should end with closing brace", pretty.trim().endsWith("}"));
    }
}
