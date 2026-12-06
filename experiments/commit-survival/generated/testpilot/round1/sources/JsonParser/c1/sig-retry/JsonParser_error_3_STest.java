package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonParser_error_3_STest {

    @Test
    public void testError() {
        IllegalArgumentException cause = new IllegalArgumentException("bad argument");
        try {
            // The method is expected to throw a JsonIoException that wraps the supplied cause.
            JsonParser parser = new JsonParser();
            parser.error("test message", cause);
            fail("Expected JsonIoException to be thrown");
        } catch (Exception ex) {
            // Verify the thrown exception type.
            assertTrue("Exception should be JsonIoException", ex instanceof JsonIoException);
            JsonIoException jsonIoEx = (JsonIoException) ex;

            // Verify the message passed to the error method is used as the exception message.
            assertEquals("test message", jsonIoEx.getMessage());

            // Verify the original exception is preserved as the cause.
            assertSame("The original cause should be set as the exception cause", cause, jsonIoEx.getCause());
        }
    }
}
