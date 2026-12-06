package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code CharacterPrimArrayFactory#newInstance(Class<?>, JsonObject, Resolver)} method.
 */
public class CharacterPrimArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange: create a mock JsonObject that returns a known String for the "val" key.
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        String source = "HelloWorld";
        // The factory may call either getString or get – stub both to be safe.
        Mockito.when(jsonObject.getString("val")).thenReturn(source);
        Mockito.when(jsonObject.get("val")).thenReturn(source);

        // Resolver is not used for primitive char arrays, but we provide a mock anyway.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act: invoke the factory.
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        Object result = factory.newInstance(char[].class, jsonObject, resolver);

        // Assert: the result must be a char[] containing the characters of the source string.
        assertTrue("Result should be a char[]", result instanceof char[]);
        char[] chars = (char[]) result;
        assertArrayEquals("Char array content must match source string".toCharArray(), chars);
    }
}
