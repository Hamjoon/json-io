package com.cedarsoftware.io.factory;

import com.cedarsoftware.util.io.JsonObject;
import com.cedarsoftware.util.io.Resolver;
import com.cedarsoftware.util.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Converter that will be returned by the Resolver
        Converter converter = mock(Converter.class);
        // Simple conversion logic for the test
        when(converter.convert(any(), any()))
                .thenAnswer(invocation -> {
                    Object src = invocation.getArgument(0);
                    Class<?> target = invocation.getArgument(1);
                    if (target == Integer.class) {
                        return (src instanceof Number) ? ((Number) src).intValue() : src;
                    }
                    if (target == Long.class) {
                        return (src instanceof Number) ? ((Number) src).longValue() : src;
                    }
                    return src;
                });

        // Mock the Resolver to return the mocked Converter
        Resolver resolver = mock(Resolver.class);
        when(resolver.getConverter()).thenReturn(converter);

        // Mock a nested JsonObject that represents a Long value
        JsonObject nestedJson = mock(JsonObject.class);
        when(nestedJson.getType()).thenReturn(Long.class);
        when(nestedJson.hasValue()).thenReturn(true);
        when(nestedJson.getValue()).thenReturn(10); // integer that should become Long

        // Items array: plain Integer, nested JsonObject, and a null entry
        Object[] items = new Object[] { 5, nestedJson, null };

        // Mock the main JsonObject that holds the items
        JsonObject jObj = mock(JsonObject.class);
        when(jObj.getItems()).thenReturn(items);
        // setTarget should simply return the object passed to it (the created array)
        when(jObj.setTarget(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Create an ArrayFactory that knows it should build Integer[] arrays
        ArrayFactory<Integer[]> factory = new ArrayFactory<Integer[]>(Integer[].class) {
            // No additional implementation needed for this test
        };

        // ----- Act -----------------------------------------------------------
        Integer[] result = factory.newInstance(Integer[].class, jObj, resolver);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Resulting array must not be null", result);
        assertEquals("Array length must match items length", items.length, result.length);
        assertEquals("First element should be the original Integer", Integer.valueOf(5), result[0]);
        assertEquals("Second element should be converted Long → Integer", Integer.valueOf(10), result[1]);
        assertNull("Third element should remain null", result[2]);

        // Verify that conversion was invoked as expected
        verify(converter).convert(5, Integer.class);               // direct conversion
        verify(converter).convert(10, Long.class);                // nested JsonObject conversion to Long
        verify(converter).convert(anyLong(), eq(Integer.class)); // fallback conversion after type mismatch
    }
}
