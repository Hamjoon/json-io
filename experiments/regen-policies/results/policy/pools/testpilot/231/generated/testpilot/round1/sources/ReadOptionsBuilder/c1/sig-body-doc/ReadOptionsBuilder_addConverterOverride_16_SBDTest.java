package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.convert.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SBDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange: create a builder and a simple Convert implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Convert<Object> conversionFunction = new Convert<Object>() {
            @Override
            public Object convert(Object source) {
                // simple conversion: call toString()
                return source == null ? null : source.toString();
            }
        };

        Class<?> sourceClass = Integer.class;
        Class<?> targetClass = String.class;

        // Act: add the converter override
        builder.addConverterOverride(sourceClass, targetClass, conversionFunction);

        // Use reflection to reach the internal map that stores overrides
        // ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The "options" object has a field "converterOptions"
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // The "converterOptions" object has a field "converterOverrides" which is a Map
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> overridesMap = (Map<?, ?>) overridesField.get(converterOptions);

        // Assert: the map should contain exactly one entry and the value should be our conversionFunction
        assertEquals("There should be exactly one converter override registered", 1, overridesMap.size());

        // The key is created via Converter.pair(source, target). We don't need to know its exact type;
        // we can simply verify that the stored value is our conversionFunction.
        boolean containsFunction = overridesMap.containsValue(conversionFunction);
        assertTrue("The converterOverrides map should contain the supplied conversion function", containsFunction);
    }
}
