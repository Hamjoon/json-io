package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Convert;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_SBTest {

    @Test
    public void testAddConverterOverride() {
        // Arrange – create a conversion function that turns a String into an Integer
        Convert<Object> stringToInt = src -> Integer.valueOf((String) src);

        // Act – add the override using primitive source type (int) to verify wrapper conversion
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addConverterOverride(int.class, Integer.class, stringToInt);

        // Use reflection to reach the internal map that stores the overrides
        try {
            // ReadOptionsBuilder has a private field named "options"
            java.lang.reflect.Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // The options object has a field "converterOptions"
            java.lang.reflect.Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
            converterOptionsField.setAccessible(true);
            Object converterOptions = converterOptionsField.get(options);

            // The converterOptions object has a field "converterOverrides"
            java.lang.reflect.Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
            overridesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>> overrides =
                    (Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>>) overridesField.get(converterOptions);

            // Build the expected key – both source and target should be wrapper classes after conversion
            AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>> expectedKey =
                    new AbstractMap.SimpleImmutableEntry<>(Integer.class, Integer.class);

            // Assert that the map contains the expected entry and that the stored function is the same instance
            assertTrue("Converter overrides should contain the expected key", overrides.containsKey(expectedKey));
            assertSame("Stored conversion function should be the one supplied",
                    stringToInt, overrides.get(expectedKey));

        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while inspecting ReadOptionsBuilder internals: " + e);
        }
    }
}
