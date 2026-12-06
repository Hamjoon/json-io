package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_SDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Create a builder and add a coercion mapping
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.coerceClass("java.util.ArrayList", LinkedList.class);

        // The method should return the same builder instance for chaining
        assertSame("coerceClass should return the same builder for chaining", builder, returned);

        // Add a second mapping for the same source class to verify that the later call overwrites the first
        builder.coerceClass("java.util.ArrayList", HashSet.class);

        // Build the ReadOptions instance
        Object readOptions = builder.build();   // concrete type is com.cedarsoftware.io.ReadOptions

        // Try to obtain the internal map that stores the coercions.
        // The map may be stored in the builder or in the built ReadOptions instance.
        Map<String, Class<?>> coerceMap = null;

        // 1. Prefer a public getter if it exists.
        try {
            Method getter = readOptions.getClass().getMethod("getCoerceClassMap");
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> map = (Map<String, Class<?>>) getter.invoke(readOptions);
            coerceMap = map;
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to reflection on fields.
        }

        // 2. If still null, look for a field named "coerceClassMap" in the built object.
        if (coerceMap == null) {
            try {
                Field mapField = readOptions.getClass().getDeclaredField("coerceClassMap");
                mapField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Class<?>> map = (Map<String, Class<?>>) mapField.get(readOptions);
                coerceMap = map;
            } catch (NoSuchFieldException ignored) {
                // Not present – continue.
            }
        }

        // 3. If still null, inspect the builder (the map is definitely there after the calls above).
        if (coerceMap == null) {
            Field mapField = builder.getClass().getDeclaredField("coerceClassMap");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> map = (Map<String, Class<?>>) mapField.get(builder);
            coerceMap = map;
        }

        // Verify that we successfully retrieved the map.
        assertNotNull("Coerce map should not be null", coerceMap);

        // Verify that the map contains the expected entry and that the second call overwrote the first.
        assertEquals("The destination class should be HashSet after the second call",
                HashSet.class, coerceMap.get("java.util.ArrayList"));
        assertEquals("Map should contain exactly one entry", 1, coerceMap.size());
    }
}
