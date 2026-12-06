package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link CharacterPrimArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CharacterPrimArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        JsonObject mockJsonObject = Mockito.mock(JsonObject.class);
        String source = "Hello, World!";
        // The factory reads the underlying value from JsonObject; we simulate a JSON string.
        Mockito.when(mockJsonObject.getValue()).thenReturn(source);

        // Act
        char[] result = factory.newInstance(char[].class, mockJsonObject, Mockito.mock(Resolver.class));

        // Assert
        assertNotNull("Resulting char array should not be null", result);
        assertArrayEquals("The char array should match the characters of the source string",
                source.toCharArray(), result);
    }
}
