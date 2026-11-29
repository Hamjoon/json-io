package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.Converter;
import com.cedarsoftware.util.io.Convert;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SBDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange: create builder and a mock Convert implementation
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        Convert<Object> mockConvert = (Convert<Object>) Mockito.mock(Convert.class);

        // Act: add a converter override for String -> Integer
        builder.addConverterOverride(String.class, Integer.class, mockConvert);

        // Use reflection to reach the internal map that stores overrides
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From 'options', get the private 'converterOptions' field
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // 3. From 'converterOptions', get the private 'converterOverrides' map
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> overrides = (Map<Object, Object>) overridesField.get(converterOptions);

        // Build the expected key using the same utility the builder uses
        Object expectedKey = Converter.pair(String.class, Integer.class);

        // Assert: the map contains the key and the associated value is the mock we supplied
        assertTrue("Converter overrides should contain the expected key", overrides.containsKey(expectedKey));
        assertSame("Converter override value should be the mock Convert instance", mockConvert, overrides.get(expectedKey));
    }
}
