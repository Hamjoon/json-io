package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#getLogMessage(String, Object[])}.
 */
public class MetaUtils_getLogMessage_1_STest {

    @Test
    public void testGetLogMessage() {
        // Arrange
        String methodName = "myMethod";
        Object[] args = new Object[] {
                "stringValue",
                42,
                null,
                new int[] {1, 2, 3}
        };

        // Act
        String logMessage = MetaUtils.getLogMessage(methodName, args);

        // Assert – basic structure
        assertNotNull("Log message should never be null", logMessage);
        assertThat("Log message should start with the method name followed by '('",
                logMessage, Matchers.startsWith(methodName + "("));
        assertThat("Log message should end with ')'",
                logMessage, Matchers.endsWith(")"));

        // Assert – each argument appears in the message
        assertThat("String argument should be present", logMessage, Matchers.containsString("stringValue"));
        assertThat("Integer argument should be present", logMessage, Matchers.containsString("42"));
        assertThat("Null argument should be represented as 'null'", logMessage, Matchers.containsString("null"));

        // The array argument representation is implementation‑dependent.
        // We only require that something representing the array is present.
        // The default toString of an int[] is like "[I@<hash>", which contains the class name "[I".
        assertThat("Array argument should be represented in some form",
                logMessage, Matchers.containsString("[I"));

        // Assert – correct number of commas (args.length‑1)
        long commaCount = logMessage.chars().filter(ch -> ch == ',').count();
        assertEquals("There should be exactly " + (args.length - 1) + " commas separating arguments",
                args.length - 1, commaCount);
    }
}
