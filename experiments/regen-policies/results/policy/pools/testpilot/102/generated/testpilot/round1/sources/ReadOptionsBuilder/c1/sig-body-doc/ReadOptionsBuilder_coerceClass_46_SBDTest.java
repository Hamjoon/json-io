package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SBDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange – a known class name and a destination class
        String sourceClassName = "java.util.ArrayList";
        Class<?> destClass = java.util.LinkedHashSet.class;

        // Act – build the options with a coercion entry
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.coerceClass(sourceClassName, destClass);
        // The builder creates a ReadOptions instance via build()
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal map that stores coercions
        Field mapField = ReadOptions.class.getDeclaredField("coercedTypes");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) mapField.get(options);

        // Assert – the map contains the expected entry
        assertNotNull("Coerced map should not be null", coercedMap);
        assertEquals("Coerced map should contain exactly one entry", 1, coercedMap.size());

        Class<?> sourceClass = Class.forName(sourceClassName);
        assertTrue("Coerced map should contain the source class as a key", coercedMap.containsKey(sourceClass));
        assertEquals("Destination class should be the one supplied", destClass, coercedMap.get(sourceClass));

        // Also verify that an unknown class name does not add an entry
        builder = new ReadOptionsBuilder();
        builder.coerceClass("non.existent.ClassName", String.class);
        options = builder.build();
        mapField = ReadOptions.class.getDeclaredField("coercedTypes");
        mapField.setAccessible(true);
        coercedMap = (Map<Class<?>, Class<?>>) mapField.get(options);
        assertTrue("Coerced map should be empty when source class cannot be resolved", coercedMap.isEmpty());
    }
}
