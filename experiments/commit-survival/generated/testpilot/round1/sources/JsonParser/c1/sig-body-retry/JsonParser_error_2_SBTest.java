package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonParser_error_2_SBTest {

    @Test
    public void testError() {
        // Arrange – create a parser instance. The JsonParser constructor requires a FastReader
        // and a Resolver; for this test they are not used, so we can safely pass null.
        JsonParser parser = new JsonParser(null, null);

        // The message we will pass to the error method
        String msg = "test error message";

        try {
            // Act – invoke the protected error(String) method via reflection
            java.lang.reflect.Method errorMethod = JsonParser.class.getDeclaredMethod("error", String.class);
            errorMethod.setAccessible(true);
            errorMethod.invoke(parser, msg);

            // If we get here, the method did not throw as expected
            fail("Expected JsonIoException to be thrown by JsonParser#error(String)");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            // The reflective call wraps the actual exception – unwrap it
            Throwable cause = ite.getCause();

            // Assert – the cause must be a JsonIoException and contain our message
            assertTrue("Expected cause to be JsonIoException", cause instanceof JsonIoException);
            assertThat(cause.getMessage(), Matchers.containsString(msg));
        } catch (Exception e) {
            // Any other exception means the test setup is wrong
            fail("Unexpected exception while invoking error method: " + e);
        }
    }
}
