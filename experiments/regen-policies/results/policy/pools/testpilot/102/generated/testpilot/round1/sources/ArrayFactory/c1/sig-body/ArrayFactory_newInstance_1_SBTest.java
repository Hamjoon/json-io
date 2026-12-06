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
        // Mock a JsonObject that returns a simple String[] as its items.
        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        String[] sourceItems = new String[] { "first", "second" };
        Mockito.when(jsonObject.getItems()).thenReturn(sourceItems);
        // setTarget should simply return the array that is passed to it.
        Mockito.when(jsonObject.setTarget(Mockito.any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Mock a Converter that just returns the supplied value unchanged.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Mock a Resolver that supplies the above Converter.
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getConverter()).thenReturn(converter);

        // Create an ArrayFactory and force it to work with String[] arrays.
        ArrayFactory factory = Mockito.spy(new ArrayFactory());
        Mockito.doReturn(String[].class).when(factory).getType();

        // ----- Act -----------------------------------------------------------
        Object result = factory.newInstance(String[].class, jsonObject, resolver);

        // ----- Assert --------------------------------------------------------
        // The result should be the same array that was set as the target.
        assertTrue(result instanceof String[]);
        String[] resultArray = (String[]) result;
        assertThat(resultArray, arrayContaining("first", "second"));

        // Verify that the converter was invoked for each element.
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(String.class));

        // Verify that JsonObject methods were called as expected.
        Mockito.verify(jsonObject).getItems();
        Mockito.verify(jsonObject).setTarget(Mockito.any());
    }
}
