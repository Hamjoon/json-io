package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SBTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // source and target types
        Class<?> source = Integer.class;
        Class<?> target = String.class;

        // a simple conversion function
        @SuppressWarnings("unchecked")
        Convert<Integer, String> conversion = (src, ctx) -> "converted:" + src;

        // Act
        builder.addConverterOverride(source, target, conversion);

        // ---- Use reflection to reach the internal map where the override is stored ----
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

        // 4. Build the expected key using Converter.pair(source, target)
        Class<?> converterClass = Class.forName("com.cedarsoftware.io.Converter");
        Method pairMethod = converterClass.getDeclaredMethod("pair", Class.class, Class.class);
        pairMethod.setAccessible(true);
        Object expectedKey = pairMethod.invoke(null, source, target);

        // Assert
        assertTrue("Converter overrides map should contain the expected key", overrides.containsKey(expectedKey));
        assertSame("The stored conversion function should be the same instance that was added",
                conversion, overrides.get(expectedKey));
    }
}
