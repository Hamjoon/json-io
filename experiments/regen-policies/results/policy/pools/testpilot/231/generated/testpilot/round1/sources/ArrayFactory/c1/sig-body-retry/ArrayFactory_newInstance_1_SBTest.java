package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.io.Converter;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ArrayFactory#newInstance(Class<?>, JsonObject, Resolver)} method.
 */
public class ArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        /* -------------------------------------------------
         *  1.  When JsonObject#getItems() returns null the
         *      factory must set the target to null and
         *      return null.
         * ------------------------------------------------- */
        JsonObject nullObj = Mockito.mock(JsonObject.class);
        Mockito.when(nullObj.getItems()).thenReturn(null);
        // setTarget(null) should return null (the value that the factory will finally return)
        Mockito.when(nullObj.setTarget(Mockito.isNull())).thenReturn(null);

        Resolver resolverForNull = Mockito.mock(Resolver.class);
        // Converter is never used in the null‑items path, but we provide a mock anyway.
        Mockito.when(resolverForNull.getConverter()).thenReturn(Mockito.mock(Converter.class));

        ArrayFactory factory = new ArrayFactory(String[].class);
        Object resultWhenNull = factory.newInstance(String[].class, nullObj, resolverForNull);
        assertNull("Factory should return null when JsonObject items are null", resultWhenNull);

        /* -------------------------------------------------
         *  2.  When JsonObject#getItems() returns a non‑null
         *      array the factory must create a new array of the
         *      component type, convert each element (using the
         *      supplied Converter) and finally set the target.
         * ------------------------------------------------- */
        JsonObject obj = Mockito.mock(JsonObject.class);
        Object[] items = new Object[] { "alpha", "beta" };
        Mockito.when(obj.getItems()).thenReturn(items);
        // setTarget should simply return the array that the factory passes to it.
        Mockito.when(obj.setTarget(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock Resolver and Converter
        Resolver resolver = Mockito.mock(Resolver.class);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(resolver.getConverter()).thenReturn(converter);

        // The converter is asked to convert each element to the component type (String.class).
        // For this test we just echo the original value.
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Invoke the method under test
        Object result = factory.newInstance(String[].class, obj, resolver);

        // Verify the result is a String[] with the expected contents
        assertTrue("Result should be an instance of String[]", result instanceof String[]);
        String[] array = (String[]) result;
        assertArrayEquals("Array contents should match the converted values",
                          new String[] { "alpha", "beta" }, array);
    }
}
