package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_SBDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange: create a builder and a simple Convert implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use a primitive type to verify that the builder normalises it to its wrapper class
        Class<?> source = int.class;          // should become Integer.class inside the builder
        Class<?> target = String.class;

        Convert<Integer> convert = (Convert<Integer>) obj -> obj == null ? null : obj.toString();

        // Act: add the converter override
        builder.addConverterOverride(source, target, convert);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to reach the private converterOverrides map
        // 1. Get the 'converterOptions' field from ReadOptions
        Field converterOptionsField = ReadOptions.class.getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // 2. Get the 'converterOverrides' field from the converterOptions object
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>> overrides =
                (Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>>) overridesField.get(converterOptions);

        // Assert: the map contains exactly one entry with the expected (wrapper) key and value
        assertEquals("There should be exactly one converter override registered", 1, overrides.size());

        AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>> expectedKey =
                new AbstractMap.SimpleImmutableEntry<>(Integer.class, String.class);

        assertTrue("Converter overrides should contain the expected key", overrides.containsKey(expectedKey));
        assertSame("The stored Convert instance should be the same as the one supplied",
                convert, overrides.get(expectedKey));
    }
}
