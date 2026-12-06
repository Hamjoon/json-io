package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonParser#getMessage(String)}.
 */
public class JsonParser_getMessage_4_STest {

    @Test
    public void testGetMessage() {
        // Arrange – create the required collaborators for JsonParser
        FastReader fastReader = new FastReader(new StringReader(""));
        Resolver resolver = new Resolver() {
            @Override
            public Class<?> resolveClass(String className) {
                // No custom class resolution needed for this test
                return null;
            }

            @Override
            public Object resolveObject(Object obj) {
                // No custom object resolution needed for this test
                return obj;
            }
        };
        JsonParser parser = new JsonParser(fastReader, resolver);

        String input = "sample error message";

        // Act
        String result = parser.getMessage(input);

        // Assert
        assertNotNull("Result should never be null", result);
        // The implementation prefixes the supplied message with some context.
        // We only assert that the original message is present in the output.
        assertThat("Result should contain the original message", result,
                Matchers.containsString(input));
        // Additionally, the result should contain the word "Error" (common in JsonParser messages)
        assertThat("Result should contain the word 'Error'", result,
                Matchers.containsString("Error"));
    }
}
