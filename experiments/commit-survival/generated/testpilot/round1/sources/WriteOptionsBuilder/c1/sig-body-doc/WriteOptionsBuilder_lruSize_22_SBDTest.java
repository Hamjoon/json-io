package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_22_SBDTest {

    @Test
    public void testLruSize() throws Exception {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to reach the private WriteOptions instance inside the builder
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder); // WriteOptions instance

        // -----------------------------------------------------------------
        // Populate the original caches with dummy data so we can verify they are copied
        // -----------------------------------------------------------------
        // accessorsCache : Map<Class<?>, List<Accessor>>
        Field accessorsCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> originalAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        originalAccessorsCache.put(String.class, Collections.emptyList());

        // classMetaCache : Map<Class<?>, Map<String, java.lang.reflect.Field>>
        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);
        originalClassMetaCache.put(Integer.class, Collections.emptyMap());

        // Keep references to the original cache objects for later comparison
        Object originalAccessorsCacheInstance = originalAccessorsCache;
        Object originalClassMetaCacheInstance = originalClassMetaCache;

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        builder.lruSize(5);

        // -----------------------------------------------------------------
        // Verify that the lruSize field was updated
        // -----------------------------------------------------------------
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int lruSizeValue = (int) lruSizeField.get(options);
        assertEquals("LRU size should be set to the value passed to lruSize()", 5, lruSizeValue);

        // -----------------------------------------------------------------
        // Verify that new cache instances were created (different objects)
        // -----------------------------------------------------------------
        Map<Class<?>, List<Accessor>> newAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        assertNotSame("accessorsCache should be replaced with a new instance", originalAccessorsCacheInstance, newAccessorsCache);
        assertNotSame("classMetaCache should be replaced with a new instance", originalClassMetaCacheInstance, newClassMetaCache);

        // -----------------------------------------------------------------
        // Verify that the new caches are of type LRUCache (class name contains "LRUCache")
        // -----------------------------------------------------------------
        assertTrue("accessorsCache should be an LRUCache",
                newAccessorsCache.getClass().getSimpleName().contains("LRUCache"));
        assertTrue("classMetaCache should be an LRUCache",
                newClassMetaCache.getClass().getSimpleName().contains("LRUCache"));

        // -----------------------------------------------------------------
        // Verify that the previously stored entries were copied into the new caches
        // -----------------------------------------------------------------
        assertTrue("New accessorsCache must contain the previously stored key",
                newAccessorsCache.containsKey(String.class));
        assertTrue("New classMetaCache must contain the previously stored key",
                newClassMetaCache.containsKey(Integer.class));
    }
}
