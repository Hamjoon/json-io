package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link CharacterPrimArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CharacterPrimArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange: create the factory and a real JsonObject that holds a String value.
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        // JsonObject stores the raw JSON value; for a char[] the JSON representation is a String.
        JsonObject jsonObject = new JsonObject("Hello");

        // Act: invoke the method under test.
        char[] result = factory.newInstance(char[].class, jsonObject, new Resolver() {
            @Override
            public Object resolve(Object o) {
                // No special resolution needed for this test.
                return o;
            }
        });

        // Assert: the returned array should contain the characters of the original string.
        assertArrayEquals(new char[]{'H', 'e', 'l', 'l', 'o'}, result);
    }
}
