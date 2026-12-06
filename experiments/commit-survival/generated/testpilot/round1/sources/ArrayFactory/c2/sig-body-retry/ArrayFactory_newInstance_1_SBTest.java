package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.io.Converter;          // <-- correct package for Converter
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code ArrayFactory#newInstance(Class<?>, JsonObject, Resolver)} method.
 */
public class ArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that represents the whole array.
        JsonObject root = mock(JsonObject.class);

        // Mock a JsonObject that will appear as an element inside the array.
        JsonObject elementObj = mock(JsonObject.class);
        // getJavaType returns a Class; use a cast to avoid generic‑capture issues.
        when(elementObj.getJavaType()).thenReturn((Class<?>) Integer.class);
        when(elementObj.hasValue()).thenReturn(true);
        when(elementObj.getValue()).thenReturn(5); // nested value

        // The JSON array contains: 1, the JsonObject element, and a null.
        Object[] jsonArray = new Object[]{1, elementObj, null};
        when(root.getJsonArray()).thenReturn(jsonArray);

        // Mock the Resolver and its Converter.
        Resolver resolver = mock(Resolver.class);
        Converter converter = mock(Converter.class);
        when(resolver.getConverter()).thenReturn(converter);
        // The converter simply returns the supplied value unchanged.
        when(converter.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));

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
        verify(root).setTarget(array);

        // Verify that the converter was invoked for each non‑null element.
        verify(converter, times(2)).convert(any(), eq(int.class));

        // Ensure no unexpected interactions.
        verifyNoMoreInteractions(root, resolver, converter, elementObj);
    }
}
