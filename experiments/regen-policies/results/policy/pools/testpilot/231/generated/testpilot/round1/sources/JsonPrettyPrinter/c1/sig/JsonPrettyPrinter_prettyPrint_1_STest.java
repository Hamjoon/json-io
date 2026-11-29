package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class JsonPrettyPrinter_prettyPrint_1_STest {

    @Test
    public void testPrettyPrint() {
        // a compact JSON string
        String compact = "{\"a\":1,\"b\":[2,3]}";

        // invoke the pretty printer
        String pretty = JsonPrettyPrinter.prettyPrint(compact);

        // basic sanity checks
        assertNotNull("Result should not be null", pretty);
        assertFalse("Result should not be empty", pretty.isEmpty());

        // the pretty‑printed output should contain line breaks and indentation
        assertThat(pretty, Matchers.containsString("\n"));
        assertThat(pretty, Matchers.containsString("  \"a\""));
        assertThat(pretty, Matchers.containsString("  \"b\""));
        assertThat(pretty, Matchers.containsString("["));
        assertThat(pretty, Matchers.containsString("]"));

        // pretty‑printing an already pretty‑printed string should be idempotent
        String prettyAgain = JsonPrettyPrinter.prettyPrint(pretty);
        assertEquals("Pretty‑printing an already pretty string should be idempotent",
                     pretty, prettyAgain);
    }
}
