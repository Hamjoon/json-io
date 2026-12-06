package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_23_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Create a builder with default options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to reach the private 'options' field inside the builder
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // -----------------------------------------------------------------
        // Access the internal caches and the lruSize field
        // -----------------------------------------------------------------
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);

        Field accessorsCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> originalAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);

        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // -----------------------------------------------------------------
        // Populate the caches with a known entry so we can verify it survives
        // -----------------------------------------------------------------
        originalAccessorsCache.put(String.class, Collections.emptyList());
        originalClassMetaCache.put(String.class, new HashMap<>());

        // Keep references to the original cache objects for later comparison
        Object originalAccessorsCacheInstance = originalAccessorsCache;
        Object originalClassMetaCacheInstance = originalClassMetaCache;

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        int newSize = 7;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // Verify that the lruSize field was updated
        // -----------------------------------------------------------------
        int actualSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the value passed to lruSize()", newSize, actualSize);

        // -----------------------------------------------------------------
        // Retrieve the (potentially) new cache instances
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> newAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // -----------------------------------------------------------------
        // The caches should be new objects (not the same instances as before)
        // -----------------------------------------------------------------
        assertNotSame("accessorsCache should be replaced with a new LRUCache instance",
                originalAccessorsCacheInstance, newAccessorsCache);
        assertNotSame("classMetaCache should be replaced with a new LRUCache instance",
                originalClassMetaCacheInstance, newClassMetaCache);

        // -----------------------------------------------------------------
        // The previously stored entries must still be present after the swap
        // -----------------------------------------------------------------
        assertTrue("accessorsCache must retain previously stored entries after lruSize()",
                newAccessorsCache.containsKey(String.class));
        assertTrue("classMetaCache must retain previously stored entries after lruSize()",
                newClassMetaCache.containsKey(String.class));
    }
}
