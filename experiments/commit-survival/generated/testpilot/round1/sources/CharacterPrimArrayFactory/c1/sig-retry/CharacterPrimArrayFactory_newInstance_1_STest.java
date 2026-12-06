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
        // Arrange
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        // ---- Successful conversion when the JsonObject contains a char[] value ----
        JsonObject arrayObj = Mockito.mock(JsonObject.class);
        char[] source = new char[]{'h', 'e', 'l', 'l', 'o'};
        Mockito.when(arrayObj.getValue()).thenReturn(source);

        char[] result = (char[]) factory.newInstance(char[].class, arrayObj, Mockito.mock(Resolver.class));

        // Verify that the returned array matches the source array
        assertArrayEquals(source, result);

        // ---- Failure when the JsonObject does not contain a convertible value ----
        JsonObject badObj = Mockito.mock(JsonObject.class);
        Mockito.when(badObj.getValue()).thenReturn(12345); // an Integer is not convertible to char[]

        try {
            factory.newInstance(char[].class, badObj, Mockito.mock(Resolver.class));
            fail("Expected JsonIoException to be thrown for non‑convertible JsonObject value");
        } catch (JsonIoException e) {
            // Expected path – verify that the exception message mentions the problem
            assertTrue(e.getMessage().toLowerCase().contains("char"));
        }
    }
}
