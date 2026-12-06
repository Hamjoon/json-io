package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Convert;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_SBDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> source = Integer.class;
        Class<?> target = String.class;
        @SuppressWarnings("unchecked")
        Convert<Integer> convert = (Convert<Integer>) Mockito.mock(Convert.class);

        // Act
        builder.addConverterOverride(source, target, convert);

        // Use reflection to reach the internal map that stores the overrides
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>> overrides =
                (Map<AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>>, Convert<?>>) overridesField.get(converterOptions);

        // Assert
        assertNotNull("Converter overrides map should not be null", overrides);
        assertEquals("Converter overrides map should contain exactly one entry", 1, overrides.size());

        AbstractMap.SimpleImmutableEntry<Class<?>, Class<?>> key = overrides.keySet().iterator().next();
        assertEquals("Source class key should be the primitive wrapper of Integer", Integer.class, key.getKey());
        assertEquals("Target class key should be the primitive wrapper of String", String.class, key.getValue());

        Convert<?> storedConvert = overrides.get(key);
        assertSame("Stored Convert instance should be the same as the one supplied", convert, storedConvert);
    }
}
