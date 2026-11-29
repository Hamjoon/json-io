package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Convert;
import com.cedarsoftware.util.io.Converter;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SBTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> source = Integer.class;   // already a primitive wrapper
        Class<?> target = String.class;    // already a primitive wrapper
        @SuppressWarnings("unchecked")
        Convert<Object> mockConvert = (Convert<Object>) Mockito.mock(Convert.class);

        // Act
        builder.addConverterOverride(source, target, mockConvert);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Reach the 'converterOptions' field inside the options object
        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // Finally, reach the 'converterOverrides' map
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> overrides = (Map<Object, Object>) overridesField.get(converterOptions);

        // Build the expected key using the same logic the builder uses
        Object expectedKey = Converter.pair(source, target);

        // Assert that the map contains the expected entry
        assertTrue("converterOverrides should contain the key for the added conversion",
                overrides.containsKey(expectedKey));
        assertSame("The stored conversion function should be the one supplied",
                mockConvert, overrides.get(expectedKey));
    }
}
