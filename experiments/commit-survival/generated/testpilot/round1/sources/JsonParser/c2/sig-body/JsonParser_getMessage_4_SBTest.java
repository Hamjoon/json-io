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
        // Arrange – create a JsonParser instance
        JsonParser parser = new JsonParser();

        // Create a mock for the internal input object that JsonParser uses.
        // The exact type of the input field is not public, so we mock it as a generic Object
        // and let Mockito create a proxy that implements the required methods.
        Object mockInput = Mockito.mock(Object.class, Mockito.withSettings()
                .defaultAnswer(Mockito.CALLS_REAL_METHODS)
                .extraInterfaces(LineColProvider.class));

        // Stub the methods that JsonParser#getMessage expects.
        Mockito.when(((LineColProvider) mockInput).getLine()).thenReturn(5);
        Mockito.when(((LineColProvider) mockInput).getCol()).thenReturn(10);
        Mockito.when(((LineColProvider) mockInput).getLastSnippet()).thenReturn("abc");

        // Inject the mock into the private 'input' field of JsonParser.
        Field inputField = JsonParser.class.getDeclaredField("input");
        inputField.setAccessible(true);
        inputField.set(parser, mockInput);

        // Act – call the method under test.
        String result = parser.getMessage("Error");

        // Assert – verify the formatted message.
        String expected = "Error\nline: 5, col: 10\nabc";
        assertEquals(expected, result);
    }

    /**
     * Helper interface that declares the methods used by JsonParser#getMessage.
     * The mock will implement this interface so that we can stub the required calls.
     */
    private interface LineColProvider {
        int getLine();
        int getCol();
        String getLastSnippet();
    }
}
