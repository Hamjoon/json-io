package com.cedarsoftware.io;

import com.cedarsoftware.util.Convert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_15_SDTest {

    // Simple source and target types for the conversion test
    static class Source { }
    static class Target { }

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and a dummy conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Convert is a functional interface with a single method `convert(Object)`.
        // Using a raw type avoids generic‑type mismatches while still allowing a lambda.
        @SuppressWarnings("unchecked")
        Convert conversion = src -> new Target();

        // Act – add the converter override
        builder.addConverterOverride(Source.class, Target.class, conversion);

        // Assert – the internal map of overrides contains exactly the entry we added
        // The field name in the current json‑io source is "converterOverrides"
        // (older versions used "converterOverridesMap"); we try both.
        Field mapField;
        try {
            mapField = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        } catch (NoSuchFieldException e) {
            mapField = ReadOptionsBuilder.class.getDeclaredField("converterOverridesMap");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> overrides = (Map<?, ?>) mapField.get(builder);

        // The map should contain exactly one entry
        assertEquals("There should be exactly one converter override registered", 1, overrides.size());

        // The key is a pair of source/target classes – we don't need the exact type,
        // just verify that the key references the correct classes.
        Object key = overrides.keySet().iterator().next();

        // The key class is internal; we inspect its fields via reflection.
        // It is expected to hold the source and target classes in fields named "source" and "target"
        // (the actual field names may differ, so we check both possibilities).
        Class<?> keyClass = key.getClass();
        Field sourceField = null, targetField = null;
        for (Field f : keyClass.getDeclaredFields()) {
            f.setAccessible(true);
            if (f.getType() == Class.class) {
                String lower = f.getName().toLowerCase();
                if (lower.contains("source")) {
                    sourceField = f;
                } else if (lower.contains("target")) {
                    targetField = f;
                }
            }
        }
        assertNotNull("Key should contain a source class field", sourceField);
        assertNotNull("Key should contain a target class field", targetField);
        assertEquals("Source class stored in key should match", Source.class, sourceField.get(key));
        assertEquals("Target class stored in key should match", Target.class, targetField.get(key));

        // Verify that the stored conversion function is the same instance we supplied
        Object storedConversion = overrides.get(key);
        assertSame("The stored conversion function should be the same instance supplied",
                conversion, storedConversion);
    }
}
