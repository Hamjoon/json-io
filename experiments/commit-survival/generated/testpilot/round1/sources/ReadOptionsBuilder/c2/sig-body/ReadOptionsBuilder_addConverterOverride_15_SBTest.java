package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_SBTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // a simple conversion function: Integer -> String
        Convert<Integer> intToString = source -> source == null ? null : source.toString();

        // Act – use primitive int as source to verify wrapper conversion
        builder.addConverterOverride(int.class, String.class, intToString);

        // Use reflection to reach the internal map that stores overrides
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // options has a field named "converterOptions"
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // converterOptions has a field named "converterOverrides"
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>> overrides =
                (Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>>) overridesField.get(converterOptions);

        // Assert – the map contains the expected entry with wrapper class Integer
        AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>> expectedKey =
                new AbstractMap.SimpleImmutableEntry<>(Integer.class, String.class);

        assertTrue("Converter overrides should contain the expected key", overrides.containsKey(expectedKey));
        assertSame("Stored conversion function should be the same instance supplied",
                intToString, overrides.get(expectedKey));
    }
}
