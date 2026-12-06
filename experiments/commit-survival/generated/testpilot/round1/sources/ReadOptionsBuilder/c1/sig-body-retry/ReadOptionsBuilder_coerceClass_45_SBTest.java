package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_SBTest {

    @Test
    public void testCoerceClass() {
        // Create a fresh builder – its internal ReadOptions should start with an empty coercedTypes map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // The builder does not expose its options directly; obtain a snapshot via build()
        ReadOptions options = builder.build();
        assertTrue("coercedTypes map should be empty initially", options.coercedTypes.isEmpty());

        // Coerce java.util.ArrayList to java.util.LinkedList
        builder.coerceClass("java.util.ArrayList", java.util.LinkedList.class);

        // Get a fresh snapshot after the coercion
        options = builder.build();
        Map<Class<?>, Class<?>> map = options.coercedTypes;

        assertEquals("coercedTypes map should contain exactly one entry after coercion", 1, map.size());
        assertSame("ArrayList should be coerced to LinkedList",
                java.util.LinkedList.class,
                map.get(java.util.ArrayList.class));

        // Attempt to coerce a non‑existent class – the map must remain unchanged
        builder.coerceClass("non.existent.ClassName", String.class);

        // Snapshot again to verify no change
        options = builder.build();
        map = options.coercedTypes;

        assertEquals("coercedTypes map should remain unchanged when source class cannot be resolved",
                1, map.size());
        assertFalse("Map should not contain a null key", map.containsKey(null));
    }
}
