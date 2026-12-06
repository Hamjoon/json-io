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

        // The result should look like: processData(sampleString, 42, null, [7, 8, 9])
        assertThat(result, Matchers.startsWith("processData("));
        assertThat(result, Matchers.endsWith(")"));
        assertThat(result, Matchers.containsString("sampleString"));
        assertThat(result, Matchers.containsString("42"));
        assertThat(result, Matchers.containsString("null"));
        // Primitive arrays are rendered with java.util.Arrays.toString → "[7, 8, 9]"
        assertThat(result, Matchers.containsString("[7, 8, 9]"));

        // ----- Scenario 2: no arguments -----
        String noArgMethod = "initialize";
        Object[] emptyArgs = new Object[0];

        String emptyResult = MetaUtils.getLogMessage(noArgMethod, emptyArgs);

        // Expected exactly "initialize()"
        assertEquals("initialize()", emptyResult);
    }
}
