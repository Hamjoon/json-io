package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class MetaUtils_getLogMessage_1_SBTest {

    @Test
    public void testGetLogMessage() {
        // Scenario 1: normal arguments, including a very long string that should be truncated
        String methodName = "testMethod";
        String shortArg = "foo";

        // create a string longer than the default max length (64)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('a');
        }
        String longArg = sb.toString();               // 100 'a's
        Object[] args = new Object[] { shortArg, longArg, null };

        String result = MetaUtils.getLogMessage(methodName, args);

        // The result must start with the method name followed by '('
        assertThat(result, Matchers.startsWith(methodName + "("));

        // The short argument must appear (it will be quoted by MetaUtils, but the raw text must be present)
        assertThat(result, Matchers.containsString(shortArg));

        // The long argument must be truncated – we only verify that the beginning of the string
        // and the ellipsis are present, without assuming the exact truncation length.
        assertThat(result, Matchers.containsString(longArg.substring(0, 10) + "..."));

        // The null argument must be rendered as the string "null"
        assertThat(result, Matchers.containsString("null"));

        // The result must end with a closing parenthesis
        assertThat(result, Matchers.endsWith(")"));

        // Scenario 2: null argument array – should produce just the method name with empty parentheses
        String noArgsResult = MetaUtils.getLogMessage("noArgs", null);
        assertEquals("noArgs()", noArgsResult);
    }
}
