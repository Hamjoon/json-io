package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_STest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and a dummy conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // a simple Convert implementation that pretends to convert a String to an Integer
        @SuppressWarnings("unchecked")
        Convert<Integer> dummyConvert = (source, targetClass) -> {
            // In a real scenario you would convert, but for the test we just return a constant
            return 123;
        };

        // Act – add the converter override
        builder.addConverterOverride(String.class, Integer.class, dummyConvert);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Try to obtain the internal map of converter overrides.
        // First, attempt to call a public accessor if it exists.
        Map<?, ?> overrides = null;
        try {
            Method accessor = options.getClass().getMethod("getConverterOverrides");
            Object result = accessor.invoke(options);
            if (result instanceof Map) {
                overrides = (Map<?, ?>) result;
            }
        } catch (NoSuchMethodException ignored) {
            // No public accessor – fall back to reflection on a private field
        }

        // If the accessor was not present, locate a private Map field via reflection
        if (overrides == null) {
            Field[] fields = options.getClass().getDeclaredFields();
            for (Field f : fields) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(options);
                    if (value instanceof Map) {
                        overrides = (Map<?, ?>) value;
                        break;
                    }
                }
            }
        }

        // Assert that we successfully retrieved the map
        assertNotNull("Converter overrides map should be present", overrides);

        // The map should contain the dummyConvert instance as a value
        assertTrue("Converter overrides should contain the added conversion function",
                overrides.values().contains(dummyConvert));

        // Additionally, verify that the map size is exactly 1 (only our entry)
        assertEquals("There should be exactly one converter override registered", 1, overrides.size());
    }
}
