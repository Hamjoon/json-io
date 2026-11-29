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
        // Arrange – create a builder and a simple conversion function
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        @SuppressWarnings("unchecked")
        Convert<Integer> lengthConverter = src -> {
            if (src == null) {
                return null;
            }
            // src is expected to be a String; return its length as Integer
            return ((String) src).length();
        };

        // Act – add the converter override
        builder.addConverterOverride(String.class, Integer.class, lengthConverter);

        // Assert – use reflection to verify the internal map was populated correctly
        Field field = ReadOptionsBuilder.class.getDeclaredField("converterOverrides");
        field.setAccessible(true);
        Object rawOuterMap = field.get(builder);
        assertNotNull("converterOverrides map should not be null", rawOuterMap);
        assertTrue("converterOverrides should be a Map", rawOuterMap instanceof Map);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<Class<?>, Convert<?>>> outerMap =
                (Map<Class<?>, Map<Class<?>, Convert<?>>> ) rawOuterMap;

        // The outer map must contain the source class key
        assertTrue("Outer map must contain source class String", outerMap.containsKey(String.class));

        Map<Class<?>, Convert<?>> innerMap = outerMap.get(String.class);
        assertNotNull("Inner map for String source should not be null", innerMap);

        // The inner map must contain the target class key and the exact converter instance
        assertTrue("Inner map must contain target class Integer", innerMap.containsKey(Integer.class));
        assertSame("Stored converter should be the same instance that was added",
                lengthConverter, innerMap.get(Integer.class));
    }
}
