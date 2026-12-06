package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.io.StringReader;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

/**
 * Tests the {@code JsonParser#error(String)} method.
 *
 * The {@code error} method does **not** throw the exception – it creates and returns it.
 * The original test expected a thrown exception, which caused the failure.
 * This version captures the returned exception and validates its type and message.
 */
public class JsonParser_error_2_STest {

    @Test
    public void testError() {
        // JsonParser needs a Reader; we can give it an empty JSON object.
        JsonParser parser = new JsonParser(new StringReader("{}"));

        String testMessage = "Deliberate test error";

        // The error method returns a JsonIoException; it does not throw it.
        JsonIoException ex = parser.error(testMessage);

        // Verify that the returned exception is of the expected type.
        assertNotNull("The error method should return an exception", ex);
        assertTrue("Exception should be a JsonIoException", ex instanceof JsonIoException);

        // Verify that the message contains the text we passed to error().
        assertThat("Exception message should contain the supplied text",
                ex.getMessage(), containsString(testMessage));
    }
}
