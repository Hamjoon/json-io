package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_SDTest {

    // Simple source class for the conversion test
    public static class SourceClass {
        public String value = "source";
    }

    // Simple target class for the conversion test
    public static class TargetClass {
        public String value;

        public TargetClass(String value) {
            this.value = value;
        }
    }

    @Test
    public void testAddConverterOverride() throws Exception {
        // Create a Function implementation that turns a SourceClass into a TargetClass
        Function<SourceClass, TargetClass> converter = src -> new TargetClass("converted:" + src.value);

        // Build the ReadOptionsBuilder and add the converter override
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addConverterOverride(SourceClass.class, TargetClass.class, converter);

        // Use reflection to obtain the private map that stores the overrides
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> overrides = (Map<Object, Object>) mapField.get(builder);

        // Verify that the map now contains exactly one entry
        assertEquals("There should be exactly one converter override registered", 1, overrides.size());

        // Verify that the stored converter is the same instance we supplied
        assertTrue("The stored converter should be the one we added",
                overrides.containsValue(converter));
    }
}
