package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonParser#getMessage(String)}.
 */
public class JsonParser_getMessage_4_STest {

    @Test
    public void testGetMessage() {
        // Arrange
        JsonParser parser = new JsonParser();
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
