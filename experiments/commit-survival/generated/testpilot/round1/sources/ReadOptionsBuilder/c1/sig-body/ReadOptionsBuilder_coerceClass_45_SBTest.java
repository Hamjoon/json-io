package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_SBTest {

    @Test
    public void testCoerceClass() {
        // Create a fresh builder – its internal ReadOptions should start with an empty coercedTypes map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertTrue("coercedTypes map should be empty initially", builder.getOptions().coercedTypes.isEmpty());

        // Coerce java.util.ArrayList to java.util.LinkedList
        builder.coerceClass("java.util.ArrayList", java.util.LinkedList.class);

        // Verify that the mapping was added correctly
        Map<Class<?>, Class<?>> map = builder.getOptions().coercedTypes;
        assertEquals("coercedTypes map should contain exactly one entry after coercion", 1, map.size());
        assertSame("ArrayList should be coerced to LinkedList",
                java.util.LinkedList.class,
                map.get(java.util.ArrayList.class));

        // Attempt to coerce a non‑existent class – the map must remain unchanged
        builder.coerceClass("non.existent.ClassName", String.class);
        assertEquals("coercedTypes map should remain unchanged when source class cannot be resolved",
                1, map.size());
        assertFalse("Map should not contain the bogus class name as a key",
                map.containsKey(null));
    }
}
