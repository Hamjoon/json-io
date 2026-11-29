package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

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
        ReadOptions options = builder.build();

        // Obtain the internal map that stores coercions.
        // The public API of ReadOptions provides getCoercedTypes(); if it is not present,
        // fall back to reflection on the (possibly renamed) field.
        Map<Class<?>, Class<?>> coercedMap;
        try {
            coercedMap = options.getCoercedTypes();               // preferred public accessor
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Defensive fallback – look for a field that likely holds the map.
            // The field name has changed in newer versions; try a few common candidates.
            java.lang.reflect.Field mapField = null;
            String[] possibleNames = {"coercedTypes", "coercedTypesMap", "coercedClasses"};
            for (String name : possibleNames) {
                try {
                    mapField = ReadOptions.class.getDeclaredField(name);
                    mapField.setAccessible(true);
                    break;
                } catch (NoSuchFieldException ignored) {
                    // try next name
                }
            }
            if (mapField == null) {
                throw new AssertionError("Unable to locate the coerced‑types map in ReadOptions");
            }
            @SuppressWarnings("unchecked")
            Map<Class<?>, Class<?>> tmp = (Map<Class<?>, Class<?>>) mapField.get(options);
            coercedMap = tmp;
        }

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

        // Re‑obtain the map for the new options instance
        try {
            coercedMap = options.getCoercedTypes();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            java.lang.reflect.Field mapField = null;
            String[] possibleNames = {"coercedTypes", "coercedTypesMap", "coercedClasses"};
            for (String name : possibleNames) {
                try {
                    mapField = ReadOptions.class.getDeclaredField(name);
                    mapField.setAccessible(true);
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (mapField == null) {
                throw new AssertionError("Unable to locate the coerced‑types map in ReadOptions");
            }
            @SuppressWarnings("unchecked")
            Map<Class<?>, Class<?>> tmp = (Map<Class<?>, Class<?>>) mapField.get(options);
            coercedMap = tmp;
        }

        assertTrue("Coerced map should be empty when source class cannot be resolved", coercedMap.isEmpty());
    }
}
