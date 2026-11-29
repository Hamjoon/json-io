package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringReader;
import java.lang.reflect.Field;

/**
 * Tests the {@code getMessage(String)} method of {@link JsonParser}.
 * The method is expected to incorporate the parser's current line and column
 * numbers (if available) together with the supplied message.
 */
public class JsonParser_getMessage_4_STest {

    @Test
    public void testGetMessage() throws Exception {
        // Arrange: create a parser and force known line/column values via reflection
        FastReader fastReader = new FastReader(new StringReader("{}"));
        // The Resolver argument can be null for the purpose of this test – the parser does not
        // need any custom type resolution to exercise getMessage().
        JsonParser parser = new JsonParser(fastReader, (Resolver) null);

        // The JsonParser implementation keeps its position in private fields named "line" and "col".
        // We set them to known values so we can verify they appear in the returned message.
        Field lineField = JsonParser.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(parser, 5);

        Field colField = JsonParser.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(parser, 10);

        // Act: obtain the formatted message
        String result = parser.getMessage("sample error");

        // Assert: the result should contain the line, column and the original message text.
        assertThat(result, Matchers.allOf(
                Matchers.containsString("5"),
                Matchers.containsString("10"),
                Matchers.containsString("sample error")
        ));
    }
}
