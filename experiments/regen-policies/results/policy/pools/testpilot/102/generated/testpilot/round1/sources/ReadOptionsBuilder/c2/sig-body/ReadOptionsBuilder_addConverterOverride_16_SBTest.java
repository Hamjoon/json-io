package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addConverterOverride(Class, Class, Convert)}.
 */
public class ReadOptionsBuilder_addConverterOverride_16_SBTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use primitive types to verify that they are converted to wrapper classes internally
        Class<?> sourcePrimitive = int.class;
        Class<?> targetPrimitive = long.class;

        // Create a simple Convert implementation (could also be a Mockito mock)
        Convert<Integer, Long> conversion = (src, ctx) -> src == null ? null : src.longValue();

        // Act
        builder.addConverterOverride(sourcePrimitive, targetPrimitive, conversion);

        // Use reflection to reach the private map that stores the overrides
        // 1. Get the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2. From the options, get the 'converterOptions' field
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // 3. From the converterOptions, get the 'converterOverrides' map
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Convert<?, ?>> overrides = (Map<Object, Convert<?, ?>>) overridesField.get(converterOptions);

        // Build the expected key using the public static method Converter.pair(...)
        Object expectedKey = Converter.pair(Integer.class, Long.class); // primitives should have been wrapped

        // Assert that the map contains exactly one entry with the expected key/value
        assertEquals("There should be exactly one converter override registered", 1, overrides.size());
        assertTrue("The overrides map should contain the expected key", overrides.containsKey(expectedKey));
        assertSame("The stored conversion function should be the same instance supplied",
                conversion, overrides.get(expectedKey));
    }
}
