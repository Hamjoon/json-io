package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.mockito.Mockito;

/**
 * Tests the {@code JsonParser#error(String)} method to ensure it throws a {@link JsonIoException}
 * with the expected message.
 */
public class JsonParser_error_2_SBTest {

    @Test
    public void testError() {
        // Create a mock JsonParser that calls real methods (so error() executes its real code)
        JsonParser parser = Mockito.mock(JsonParser.class, Mockito.CALLS_REAL_METHODS);

        String testMessage = "boom! Something went wrong";

        try {
            // The error method should always throw JsonIoException
            parser.error(testMessage);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the original message
            assertThat(e.getMessage(), containsString(testMessage));
        }
    }
}
