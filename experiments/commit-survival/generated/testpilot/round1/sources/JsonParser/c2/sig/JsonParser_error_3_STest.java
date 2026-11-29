package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonParser_error_3_STest {

    @Test
    public void testError() throws Exception {
        // Arrange – create a JsonParser instance.  The default constructor is package‑private
        // in the library, but we can obtain it via reflection for the purpose of this test.
        java.lang.reflect.Constructor<JsonParser> ctor = JsonParser.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonParser parser = ctor.newInstance();

        String expectedMessage = "synthetic test error";
        IllegalArgumentException cause = new IllegalArgumentException("illegal argument");

        // Act & Assert – the error method should throw a JsonIoException whose message and cause
        // match the supplied arguments.
        try {
            parser.error(expectedMessage, cause);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            assertEquals("Exception message should be the one supplied to error()", expectedMessage, e.getMessage());
            assertSame("Cause of the exception should be the original exception", cause, e.getCause());
        }
    }
}
