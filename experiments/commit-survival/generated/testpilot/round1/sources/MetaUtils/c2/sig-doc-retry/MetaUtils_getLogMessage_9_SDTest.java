package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#getLogMessage(String, Object[])}.
 */
public class MetaUtils_getLogMessage_9_SDTest {

    @Test
    public void testGetLogMessage() {
        // ----- Scenario 1: typical arguments including a primitive array and a null -----
        String methodName = "processData";
        Object[] args = new Object[] {
                "sampleString",
                42,
                null,
                new int[] { 7, 8, 9 }
        };

        String result = MetaUtils.getLogMessage(methodName, args);

        // The actual format used by MetaUtils is:
        //   methodName("stringArg"  intArg  null  [array])
        // i.e. arguments are separated by spaces and string values are quoted.
        assertThat(result, Matchers.startsWith("processData("));
        assertThat(result, Matchers.endsWith(")"));
        // The string argument is quoted
        assertThat(result, Matchers.containsString("\"sampleString\""));
        // Numeric and null arguments appear as their toString() values
        assertThat(result, Matchers.containsString("42"));
        assertThat(result, Matchers.containsString("null"));
        // Primitive arrays are rendered with java.util.Arrays.toString → "[7, 8, 9]"
        assertThat(result, Matchers.containsString("[7, 8, 9]"));
        // No commas should appear between arguments
        assertThat(result, Matchers.not(Matchers.containsString(",")));

        // ----- Scenario 2: no arguments -----
        String noArgMethod = "initialize";
        Object[] emptyArgs = new Object[0];

        String emptyResult = MetaUtils.getLogMessage(noArgMethod, emptyArgs);

        // Expected exactly "initialize()"
        assertEquals("initialize()", emptyResult);
    }
}
