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

public class WriteOptionsBuilder_lruSize_23_SBDTest {

    @Test
    public void testLruSize() throws Exception {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Access the private 'options' field inside the builder
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // -----------------------------------------------------------------
        // Access the caches inside the WriteOptions instance
        // -----------------------------------------------------------------
        Field accCacheField = options.getClass().getDeclaredField("accessorsCache");
        accCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> accessorsCache = (Map<Class<?>, List<Accessor>>) accCacheField.get(options);

        Field metaCacheField = options.getClass().getDeclaredField("classMetaCache");
        metaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> classMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) metaCacheField.get(options);

        // -----------------------------------------------------------------
        // Populate the caches with dummy data
        // -----------------------------------------------------------------
        accessorsCache.put(String.class, Collections.emptyList());

        Map<String, java.lang.reflect.Field> intFieldMap = new HashMap<>();
        java.lang.reflect.Field valueField = Integer.class.getDeclaredField("value");
        intFieldMap.put("value", valueField);
        classMetaCache.put(Integer.class, intFieldMap);

        // Keep references to the original cache objects
        Object originalAccCache = accessorsCache;
        Object originalMetaCache = classMetaCache;

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        int newSize = 5;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // Re‑obtain the caches after the call (they should have been replaced)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> newAccCache = (Map<Class<?>, List<Accessor>>) accCacheField.get(options);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) metaCacheField.get(options);

        // -----------------------------------------------------------------
        // Verify that the LRU size was updated
        // -----------------------------------------------------------------
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the value passed to lruSize()", newSize, actualSize);

        // -----------------------------------------------------------------
        // Verify that new caches are different instances (i.e., replaced)
        // -----------------------------------------------------------------
        assertNotSame("accessorsCache should be replaced with a new instance", originalAccCache, newAccCache);
        assertNotSame("classMetaCache should be replaced with a new instance", originalMetaCache, newMetaCache);

        // -----------------------------------------------------------------
        // Verify that the new caches contain the previously stored entries
        // -----------------------------------------------------------------
        assertTrue("New accessorsCache must contain the previously stored key",
                newAccCache.containsKey(String.class));
        assertTrue("New classMetaCache must contain the previously stored key",
                newMetaCache.containsKey(Integer.class));
        assertEquals("Field map for Integer should still contain the 'value' field",
                valueField, newMetaCache.get(Integer.class).get("value"));

        // -----------------------------------------------------------------
        // Verify that the new caches are LRUCache implementations (by class name)
        // -----------------------------------------------------------------
        assertTrue("accessorsCache should be an LRUCache implementation",
                newAccCache.getClass().getSimpleName().contains("LRUCache"));
        assertTrue("classMetaCache should be an LRUCache implementation",
                newMetaCache.getClass().getSimpleName().contains("LRUCache"));
    }
}
