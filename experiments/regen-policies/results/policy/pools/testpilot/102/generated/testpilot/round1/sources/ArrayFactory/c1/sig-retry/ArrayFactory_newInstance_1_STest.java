package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        // ArrayFactory requires the target array class in its constructor.
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        Class<?> arrayClass = String[].class;               // target array type
        JsonObject json = new JsonObject();
        json.put("length", 2);                              // JsonObject tells the factory the desired length
        Resolver resolver = Mockito.mock(Resolver.class);  // resolver is not used for this simple case

        // Act
        Object result = factory.newInstance(arrayClass, json, resolver);

        // Assert
        assertTrue("Result should be an instance of String[]", result instanceof String[]);
        String[] array = (String[]) result;
        assertEquals("Array length should match the length supplied in JsonObject", 2, array.length);
        assertNull("Array elements should be initially null", array[0]);
        assertNull("Array elements should be initially null", array[1]);
    }
}
