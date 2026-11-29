package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SDTest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and dummy source/target classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        class Source {}
        class Target {}

        // a simple Convert implementation that creates a new Target instance
        Convert<Source> convert = (src, options) -> new Target();

        // Act – add the converter override
        ReadOptionsBuilder returned = builder.addConverterOverride(Source.class, Target.class, convert);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addConverterOverride should return the same builder instance", builder, returned);

        // Use reflection to inspect the private converterOverrides field
        Field field = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<Class<?>, Convert<?>>> overrides =
                (Map<Class<?>, Map<Class<?>, Convert<?>>>) field.get(builder);

        // The map must not be null and must contain an entry for our source/target pair
        assertNotNull("converterOverrides map should not be null", overrides);
        assertTrue("converterOverrides should contain the source class key", overrides.containsKey(Source.class));

        Map<Class<?>, Convert<?>> inner = overrides.get(Source.class);
        assertNotNull("Inner map for source class should not be null", inner);
        assertTrue("Inner map should contain the target class key", inner.containsKey(Target.class));

        // Verify that the stored Convert instance is the same we supplied
        Convert<?> stored = inner.get(Target.class);
        assertSame("Stored Convert instance should be the one supplied", convert, stored);
    }
}
