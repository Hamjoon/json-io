package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Convert;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code addConverterOverride} method of {@link ReadOptionsBuilder}.
 */
public class ReadOptionsBuilder_addConverterOverride_16_SBDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange: create a builder and a simple conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Convert<Integer> conversion = source -> Integer.valueOf((String) source);

        // Act: add the converter override and build the options
        builder.addConverterOverride(String.class, Integer.class, conversion);
        ReadOptions options = builder.build();

        // Use reflection to reach the internal map that stores the overrides
        // ReadOptions has a field named "converterOptions"
        Field converterOptionsField = ReadOptions.class.getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        // The converterOptions object has a field named "converterOverrides"
        Field overridesField = converterOptions.getClass().getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> overridesMap = (Map<?, ?>) overridesField.get(converterOptions);

        // Assert: the map contains exactly one entry and the stored conversion is the one we added
        assertEquals("There should be exactly one converter override registered", 1, overridesMap.size());

        // Verify that the stored conversion function is the same instance we supplied
        boolean containsOurConversion = overridesMap.values().stream().anyMatch(v -> v == conversion);
        assertTrue("The overrides map should contain the conversion function we added", containsOurConversion);
    }
}
