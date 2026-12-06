package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#size()}.
 */
public class SingletonMap_size_1_SBTest {

    @Test
    public void testSize() throws Exception {
        // 1. Verify that a freshly constructed SingletonMap reports size 0.
        SingletonMap<?, ?> emptyMap = new SingletonMap<>();
        assertEquals("Empty SingletonMap should have size 0", 0, emptyMap.size());

        // 2. Force the internal 'key' field to a non‑UNINITIALIZED value and verify size becomes 1.
        //    This avoids reliance on any public constructor that might not be present.
        SingletonMap<?, ?> map = new SingletonMap<>();
        Field keyField = SingletonMap.class.getDeclaredField("key");
        keyField.setAccessible(true);
        // Set a dummy key (any non‑null object that is not the UNINITIALIZED sentinel)
        keyField.set(map, new Object());

        assertEquals("SingletonMap with a key should have size 1", 1, map.size());
    }
}
