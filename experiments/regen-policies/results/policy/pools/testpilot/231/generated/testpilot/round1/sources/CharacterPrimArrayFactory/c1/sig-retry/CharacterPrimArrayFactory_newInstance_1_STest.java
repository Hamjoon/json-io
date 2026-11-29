package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit test for {@link CharacterPrimArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CharacterPrimArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        // Use a real JsonObject that holds the string value – this matches the way the
        // factory reads the underlying value from a JsonObject.
        String source = "Hello, World!";
        JsonObject jsonObject = new JsonObject(source);

        // Act
        char[] result = factory.newInstance(char[].class, jsonObject, (Resolver) null);

        // Assert
        assertNotNull("Resulting char array should not be null", result);
        assertArrayEquals(
                "The char array should match the characters of the source string",
                source.toCharArray(),
                result
        );
    }
}
