package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Array;
import java.lang.reflect.Type;

/**
 * Tests for {@link ArrayFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Converter that will be returned by the Resolver
        Converter converter = Mockito.mock(Converter.class);
        // Simple pass‑through conversion for Integer → Integer
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));
        // Conversion from Long → Integer (used when a JsonObject supplies a Long)
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> {
                   Object val = invocation.getArgument(0);
                   if (val instanceof Long) {
                       return ((Long) val).intValue();
                   }
                   return val;
               });
        // Conversion from any → Long (used for the nested JsonObject)
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenAnswer(invocation -> {
                   Object val = invocation.getArgument(0);
                   if (val instanceof Number) {
                       return ((Number) val).longValue();
                   }
                   return val;
               });

        // Mock the Resolver to return the mocked Converter
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getConverter()).thenReturn(converter);

        // Mock a nested JsonObject that represents a Long value
        JsonObject nestedJson = Mockito.mock(JsonObject.class);
        Mockito.when(nestedJson.getType()).thenReturn(Long.class);
        Mockito.when(nestedJson.hasValue()).thenReturn(true);
        Mockito.when(nestedJson.getValue()).thenReturn(10); // integer that should become Long

        // Items array: plain Integer, nested JsonObject, and a null entry
        Object[] items = new Object[] { 5, nestedJson, null };

        // Mock the main JsonObject that holds the items
        JsonObject jObj = Mockito.mock(JsonObject.class);
        Mockito.when(jObj.getItems()).thenReturn(items);
        // setTarget should simply return the object passed to it (the created array)
        Mockito.when(jObj.setTarget(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Create an ArrayFactory that knows it should build Integer[] arrays
        ArrayFactory<Integer[]> factory = new ArrayFactory<Integer[]>() {
            @Override
            public Class<?> getType() {
                return Integer[].class;
            }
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
        Mockito.verify(converter).convert(5, Integer.class);               // direct conversion
        Mockito.verify(converter).convert(10, Long.class);                // nested JsonObject conversion to Long
        Mockito.verify(converter).convert(Mockito.anyLong(), Integer.class); // fallback conversion after type mismatch
    }
}
