package com.cedarsoftware.io.factory;

import com.cedarsoftware.util.io.Converter;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ConvertableFactory#newInstance(Class<?>, JsonObject, Resolver)} method.
 */
public class ConvertableFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange – create mocks for JsonObject, Resolver and Converter
        JsonObject jObj = Mockito.mock(JsonObject.class);
        Resolver resolver = Mockito.mock(Resolver.class);
        Converter converter = Mockito.mock(Converter.class);

        // The JsonObject reports that it already contains a raw value
        Mockito.when(jObj.hasValue()).thenReturn(true);
        Mockito.when(jObj.getValue()).thenReturn(123);               // raw value to be converted

        // Resolver returns the mocked Converter
        Mockito.when(resolver.getConverter()).thenReturn(converter);

        // Converter converts the raw value (Integer) to the target type (String)
        Mockito.when(converter.convert(123, String.class)).thenReturn("converted");

        // JsonObject records the finished target and returns it
        Mockito.when(jObj.setFinishedTarget("converted", true)).thenReturn("converted");

        // Create a concrete ConvertableFactory that knows its target type is String
        ConvertableFactory<String> factory = new ConvertableFactory<String>(String.class) {
            @Override
            public Class<? extends String> getType() {
                return String.class;
            }
        };

        // Act – invoke the method under test
        Object result = factory.newInstance(Object.class, jObj, resolver);

        // Assert – the returned object is the converted value
        assertEquals("converted", result);

        // Verify the expected interactions
        Mockito.verify(jObj).hasValue();
        Mockito.verify(jObj).getValue();
        Mockito.verify(converter).convert(123, String.class);
        Mockito.verify(jObj).setFinishedTarget("converted", true);
    }
}
