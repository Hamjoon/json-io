package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonParser_error_3_SBTest {

    @Test
    public void testError() {
        String msg = "test error message";
        IllegalArgumentException cause = new IllegalArgumentException("root cause");

        // JsonParser.error(...) is an instance method, so create an instance first.
        JsonParser parser = new JsonParser();

        try {
            parser.error(msg, cause);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException ex) {
            // Verify that the exception message contains the original message
            assertThat(ex.getMessage(), containsString(msg));

            // Verify that the cause of the exception is the original exception
            assertSame(cause, ex.getCause());

            // Verify that the exception type is exactly JsonIoException
            assertThat(ex, instanceOf(JsonIoException.class));
        }
    }
}
