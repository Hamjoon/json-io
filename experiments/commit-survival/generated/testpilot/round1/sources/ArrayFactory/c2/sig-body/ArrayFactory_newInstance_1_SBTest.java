package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ArrayFactory#newInstance(Class<?>, JsonObject, Resolver)} method.
 */
public class ArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that represents the whole array.
        JsonObject root = Mockito.mock(JsonObject.class);

        // Mock a JsonObject that will appear as an element inside the array.
        JsonObject elementObj = Mockito.mock(JsonObject.class);
        Mockito.when(elementObj.getJavaType()).thenReturn(Integer.class);
        Mockito.when(elementObj.hasValue()).thenReturn(true);
        Mockito.when(elementObj.getValue()).thenReturn(5); // nested value

        // The JSON array contains: 1, the JsonObject element, and a null.
        Object[] jsonArray = new Object[]{1, elementObj, null};
        Mockito.when(root.getJsonArray()).thenReturn(jsonArray);

        // Mock the Resolver and its Converter.
        Resolver resolver = Mockito.mock(Resolver.class);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(resolver.getConverter()).thenReturn(converter);
        // The converter simply returns the supplied value unchanged.
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Create the factory for an int[] array.
        ArrayFactory factory = new ArrayFactory(int[].class);

        // ----- Act -----------------------------------------------------------
        Object result = factory.newInstance(int[].class, root, resolver);

        // ----- Assert --------------------------------------------------------
        // Verify that the result is an int[] with the expected contents.
        assertTrue(result instanceof int[]);
        int[] array = (int[]) result;
        assertArrayEquals(new int[]{1, 5, 0}, array); // null becomes default 0 for int

        // Verify that the JsonObject's target was set to the created array.
        Mockito.verify(root).setTarget(array);
        // Verify that the converter was invoked for each non‑null element.
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(int.class));
        // Ensure no unexpected interactions.
        Mockito.verifyNoMoreInteractions(root, resolver, converter, elementObj);
    }
}
