package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code getMessage(String)} method of {@link JsonParser}.
 */
public class JsonParser_getMessage_4_SBTest {

    @Test
    public void testGetMessage() throws Exception {
        // Arrange – create mocks for the constructor arguments required by JsonParser
        FastReader mockReader = Mockito.mock(FastReader.class);
        Resolver   mockResolver = Mockito.mock(Resolver.class);

        // Stub the methods that JsonParser#getMessage expects from the FastReader.
        Mockito.when(mockReader.getLine()).thenReturn(5);
        Mockito.when(mockReader.getCol()).thenReturn(10);
        Mockito.when(mockReader.getLastSnippet()).thenReturn("abc");

        // Create the JsonParser instance with the mocked dependencies.
        JsonParser parser = new JsonParser(mockReader, mockResolver);

        // Act – call the method under test.
        String result = parser.getMessage("Error");

        // Assert – verify the formatted message.
        String expected = "Error\nline: 5, col: 10\nabc";
        assertEquals(expected, result);
    }
}
