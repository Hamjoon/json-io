package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Array;

/**
 * Tests for {@link ArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – mock a JsonObject that will report a length of 3 for any key.
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObject.getInt(Mockito.anyString())).thenReturn(3);

        // A mock Resolver – not used by the current implementation but required by the signature.
        Resolver resolver = Mockito.mock(Resolver.class);

        // The factory under test.
        ArrayFactory factory = new ArrayFactory();

        // Act – ask the factory to create a String[] array.
        Object result = factory.newInstance(String[].class, jsonObject, resolver);

        // Assert – the result must be a String[] of length 3.
        assertTrue("Result should be an instance of String[]", result instanceof String[]);
        assertEquals("Array length should match the value supplied by JsonObject", 3,
                Array.getLength(result));

        // Verify that the factory asked the JsonObject for an integer size (the exact key name is
        // implementation‑specific, so we only verify that getInt was invoked at least once).
        Mockito.verify(jsonObject, Mockito.atLeastOnce()).getInt(Mockito.anyString());
    }
}
