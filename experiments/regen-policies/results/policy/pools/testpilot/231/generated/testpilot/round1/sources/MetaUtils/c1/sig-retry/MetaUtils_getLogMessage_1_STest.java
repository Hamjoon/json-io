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

        // The array argument is rendered by MetaUtils as a Java‑style list, e.g. "[1,2,3]".
        // Verify that the representation contains the opening bracket, the elements and the closing bracket.
        assertThat("Array argument should be represented as a list",
                logMessage, Matchers.containsString("[1,2,3]"));

        // Optional: verify that there are no commas separating the top‑level arguments
        // (the only commas should be those inside the array representation).
        long totalCommaCount = logMessage.chars().filter(ch -> ch == ',').count();
        assertEquals("Only the commas inside the array should be present", 2, totalCommaCount);
    }
}
