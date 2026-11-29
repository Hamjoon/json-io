package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SBDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        String sourceClassName = "java.util.ArrayList";
        Class<?> destClass = java.util.LinkedHashSet.class;

        // Act – valid class name
        builder.coerceClass(sourceClassName, destClass);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the map that holds coerced types is called 'coercedTypes'
        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // Assert that the map now contains the expected entry
        Class<?> sourceClass = Class.forName(sourceClassName);
        assertTrue("Coerced map should contain the source class as a key", coercedMap.containsKey(sourceClass));
        assertEquals("Coerced map should map source class to the destination class", destClass, coercedMap.get(sourceClass));

        // Act – invalid class name (should be ignored)
        int sizeBefore = coercedMap.size();
        builder.coerceClass("non.existent.ClassName", String.class);
        int sizeAfter = coercedMap.size();

        // Assert that the map size is unchanged when the source class cannot be resolved
        assertEquals("Coerced map size should remain unchanged for an unknown class name", sizeBefore, sizeAfter);
    }
}
