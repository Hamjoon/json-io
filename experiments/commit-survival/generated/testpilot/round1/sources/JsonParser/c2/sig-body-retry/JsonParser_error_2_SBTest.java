package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code JsonParser#error(String)} method to ensure it throws a {@link JsonIoException}
 * with the expected message.
 */
public class JsonParser_error_2_SBTest {

    @Test
    public void testError() {
        // Initialise a real JsonParser with a minimal, valid JSON input so that its internal
        // FastReader (used for line information) is non‑null.
        FastReader fastReader = new FastReader(new java.io.StringReader("{}"));
        JsonParser parser = new JsonParser(fastReader);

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
