package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class JsonParser_error_3_SBTest {

    @Test
    public void testError() {
        // JsonParser now requires a FastReader and a Resolver. For this test we only need
        // the error‑handling logic, which does not depend on those collaborators, so we
        // can safely pass null values.
        JsonParser parser = new JsonParser(null, null);
        IllegalArgumentException cause = new IllegalArgumentException("the cause");

        try {
            parser.error("my test error message", cause);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify that the original exception is preserved as the cause
            assertSame("Cause should be the original exception", cause, e.getCause());

            // Verify that the message contains the supplied error text
            assertThat("Exception message should contain the supplied text",
                    e.getMessage(), Matchers.containsString("my test error message"));
        }
    }
}
