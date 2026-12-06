package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code JsonParser#error(String)} method.
 */
public class JsonParser_error_2_STest {

    @Test
    public void testError() {
        // Create a real‑method mock of JsonParser so that the actual implementation of error()
        // is executed while avoiding the need for a complex constructor.
        JsonParser parser = Mockito.mock(JsonParser.class, Mockito.CALLS_REAL_METHODS);

        String testMessage = "Deliberate test error";

        try {
            // The error method is expected to throw a JsonIoException (or a subclass thereof)
            parser.error(testMessage);
            fail("Expected JsonIoException to be thrown");
        } catch (Exception e) {
            // Verify that the thrown exception is of the expected type
            assertTrue("Exception should be a JsonIoException", e instanceof JsonIoException);
            // Verify that the message contains the text we passed to error()
            assertThat(e.getMessage(), Matchers.containsString(testMessage));
        }
    }
}
