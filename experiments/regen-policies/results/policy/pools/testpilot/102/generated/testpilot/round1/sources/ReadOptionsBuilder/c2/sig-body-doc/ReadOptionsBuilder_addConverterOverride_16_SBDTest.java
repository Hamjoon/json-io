package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SBDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and a simple conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use a primitive source class to verify that the builder normalises it to its wrapper type
        Class<?> source = int.class;               // primitive int
        Class<?> target = String.class;            // target type

        Convert<String> conversion = obj -> "converted:" + obj; // simple lambda conversion

        // Act – add the converter override
        builder.addConverterOverride(source, target, conversion);

        // -----------------------------------------------------------------
        // Use reflection to reach the internal map that stores the overrides
        // -----------------------------------------------------------------
        // 1. ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. The options object has a private field named "converterOptions"
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // 3. The converterOptions object has a private field named "converterOverrides"
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> overrides = (Map<Object, Object>) overridesField.get(converterOptions);

        // Assert – the map should contain exactly one entry
        assertEquals("There should be exactly one converter override registered", 1, overrides.size());

        // The key stored by the builder must be the wrapper version of the primitive source
        Object expectedKey = Converter.pair(Integer.class, String.class);
        assertTrue("The overrides map should contain the expected key (Integer -> String)",
                overrides.containsKey(expectedKey));

        // The value stored must be the same conversion function we supplied
        Object actualValue = overrides.get(expectedKey);
        assertSame("The stored conversion function must be the same instance supplied",
                conversion, actualValue);
    }
}
