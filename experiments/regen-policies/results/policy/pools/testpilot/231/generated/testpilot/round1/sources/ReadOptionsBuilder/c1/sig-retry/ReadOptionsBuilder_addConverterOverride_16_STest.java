package com.cedarsoftware.io;

import com.cedarsoftware.util.Convert;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addConverterOverride_16_STest {

    @Test
    public void testAddConverterOverride() throws Exception {
        // Arrange – create a builder and a simple conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Convert a String to an Integer (the actual conversion logic is irrelevant for the test)
        Convert<Object> stringToInt = source -> Integer.valueOf((String) source);

        // Act – add the converter override
        builder.addConverterOverride(String.class, Integer.class, stringToInt);

        // Use reflection to obtain the private map that stores the overrides
        Field overridesField = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Convert<?>> overridesMap = (Map<Object, Convert<?>>) overridesField.get(builder);

        // Assert – the map should contain exactly one entry
        assertNotNull("Converter overrides map should not be null", overridesMap);
        assertEquals("There should be exactly one converter override registered", 1, overridesMap.size());

        // Verify that the stored key references the correct source and target classes.
        // The key type is an internal class; we inspect its fields via reflection.
        Object key = overridesMap.keySet().iterator().next();
        Class<?> keyClass = key.getClass();

        Field sourceField = keyClass.getDeclaredField("sourceClass");
        sourceField.setAccessible(true);
        Field targetField = keyClass.getDeclaredField("targetClass");
        targetField.setAccessible(true);

        Class<?> storedSource = (Class<?>) sourceField.get(key);
        Class<?> storedTarget = (Class<?>) targetField.get(key);

        assertEquals("Stored source class should be String", String.class, storedSource);
        assertEquals("Stored target class should be Integer", Integer.class, storedTarget);
    }
}
