package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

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
        Object readOptions = builder.build();   // the concrete type is com.cedarsoftware.io.ReadOptions

        // Use reflection to obtain the internal map that stores the coercions
        java.lang.reflect.Field mapField = readOptions.getClass().getDeclaredField("coerceClassMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> coerceMap = (Map<String, Class<?>>) mapField.get(readOptions);

        // Verify that the map contains the expected entry and that the second call overwrote the first
        assertNotNull("Coerce map should not be null", coerceMap);
        assertEquals("The destination class should be HashSet after the second call",
                HashSet.class, coerceMap.get("java.util.ArrayList"));
        assertEquals("Map should contain exactly one entry", 1, coerceMap.size());
    }
}
