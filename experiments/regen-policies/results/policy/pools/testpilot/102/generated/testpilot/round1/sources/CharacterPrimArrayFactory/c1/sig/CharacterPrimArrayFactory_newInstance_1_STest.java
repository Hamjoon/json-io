package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterPrimArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CharacterPrimArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange: create the factory and a mocked JsonObject that returns a String value.
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        JsonObject mockJsonObject = Mockito.mock(JsonObject.class);
        // The factory expects the JsonObject's value to be a String that will be turned into a char[].
        Mockito.when(mockJsonObject.getValue()).thenReturn("Hello");

        // Act: invoke the method under test.
        char[] result = factory.newInstance(char[].class, mockJsonObject, Mockito.mock(Resolver.class));

        // Assert: the returned array should contain the characters of the original string.
        assertArrayEquals(new char[]{'H', 'e', 'l', 'l', 'o'}, result);
    }
}
