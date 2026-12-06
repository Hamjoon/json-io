package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.util.Convert;
import com.cedarsoftware.util.Converter;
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
        Class<?> source = Integer.class;
        Class<?> target = String.class;
        @SuppressWarnings("unchecked")
        Convert<Integer, String> conversion = (Convert<Integer, String>) Mockito.mock(Convert.class);

        // Act
        builder.addConverterOverride(source, target, conversion);

        // Use reflection to reach the private `options.converterOptions.converterOverrides` map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> overrides = (Map<Object, Object>) overridesField.get(converterOptions);

        // Assert
        assertEquals("There should be exactly one converter override registered", 1, overrides.size());
        assertTrue("The registered conversion function should be present in the map", overrides.containsValue(conversion));

        // Additionally verify that the key is the expected pair (source, target) after wrapper conversion
        Object expectedKey = Converter.pair(
                com.cedarsoftware.util.ClassUtilities.toPrimitiveWrapperClass(source),
                com.cedarsoftware.util.ClassUtilities.toPrimitiveWrapperClass(target));
        assertTrue("The map should contain the correct key for the source/target pair", overrides.containsKey(expectedKey));
    }
}
