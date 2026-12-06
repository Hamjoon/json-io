package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.StringReader;

/**
 * Tests the {@code JsonParser#error(String)} method.
 */
public class JsonParser_error_2_STest {

    @Test
    public void testError() {
        // Create a minimal JsonParser instance – the actual JSON content is irrelevant
        ReadOptions options = new ReadOptions(new StringReader("{}"));
        JsonReader reader = new JsonReader(options);
        JsonParser parser = new JsonParser(reader);

        try {
            // Invoke the method under test
            parser.error("my custom error message");
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the supplied text
            assertThat(e.getMessage(), Matchers.containsString("my custom error message"));
        }
    }
}
