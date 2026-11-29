package com.cedarsoftware.io.factory;

import com.cedarsoftware.util.io.ArrayFactory;
import com.cedarsoftware.util.io.JsonObject;
import com.cedarsoftware.util.io.Resolver;
import com.cedarsoftware.util.io.Converter;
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
        // Mock the Converter to behave as an identity function.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the Resolver to return the mocked Converter.
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getConverter()).thenReturn(converter);

        // Mock a nested JsonObject that represents a value with an explicit type.
        JsonObject nested = Mockito.mock(JsonObject.class);
        // In json‑io the type information is stored as a String (the class name).
        Mockito.when(nested.getJavaType()).thenReturn(Integer.class.getName());
        Mockito.when(nested.hasValue()).thenReturn(true);
        Mockito.when(nested.getValue()).thenReturn(2); // the raw value inside the nested object

        // Prepare the array that the root JsonObject will return.
        Object[] jsonArray = new Object[] { 1, nested, null };

        // Mock the root JsonObject.
        JsonObject root = Mockito.mock(JsonObject.class);
        Mockito.when(root.getJsonArray()).thenReturn(jsonArray);
        // setTarget will be called with the created array; we just let it do nothing.
        Mockito.doNothing().when(root).setTarget(Mockito.any());

        // ----- Act -----------------------------------------------------------
        // The factory is created for Integer[] arrays.
        ArrayFactory factory = new ArrayFactory(Integer[].class);
        Object result = factory.newInstance(Integer[].class, root, resolver);

        // ----- Assert ---------------------------------------------------------
        // Verify the result is an Integer[] with the expected contents.
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an array", result.getClass().isArray());
        assertThat(result, instanceOf(Integer[].class));

        Integer[] array = (Integer[]) result;
        assertEquals("Array length should match input", 3, array.length);
        assertEquals(Integer.valueOf(1), array[0]); // direct value, converted via Converter
        assertEquals(Integer.valueOf(2), array[1]); // value extracted from nested JsonObject
        assertNull(array[2]);                       // null element stays null

        // Verify that the root JsonObject had its target set to the created array.
        Mockito.verify(root).setTarget(array);

        // Verify that the Converter was invoked for the primitive element.
        Mockito.verify(converter).convert(Integer.valueOf(1), Integer.class);
        // Verify that the Converter was invoked for the nested value after type resolution.
        Mockito.verify(converter).convert(Integer.valueOf(2), Integer.class);
    }
}
