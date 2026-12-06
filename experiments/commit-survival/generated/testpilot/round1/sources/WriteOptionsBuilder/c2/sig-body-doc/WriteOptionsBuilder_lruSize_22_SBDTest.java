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

public class WriteOptionsBuilder_lruSize_22_SBDTest {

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
        Class<?> optionsClass = options.getClass();

        // -----------------------------------------------------------------
        // Prepare the original caches with a known entry
        // -----------------------------------------------------------------
        // accessorsCache
        Field accessorsCacheField = optionsClass.getDeclaredField("accessorsCache");
        accessorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> originalAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        originalAccessorsCache.put(String.class, Collections.emptyList());

        // classMetaCache
        Field classMetaCacheField = optionsClass.getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        java.lang.reflect.Field valueField = String.class.getDeclaredField("value");
        Map<String, java.lang.reflect.Field> metaMap = new HashMap<>();
        metaMap.put("value", valueField);
        originalClassMetaCache.put(String.class, metaMap);

        // Keep references to the original cache objects for later comparison
        Map<Class<?>, List<Accessor>> savedAccessorsCacheRef = originalAccessorsCache;
        Map<Class<?>, Map<String, java.lang.reflect.Field>> savedClassMetaCacheRef = originalClassMetaCache;

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        builder.lruSize(5);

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
        // Verify that new cache objects were created (different references)
        // -----------------------------------------------------------------
        assertNotSame("accessorsCache should be replaced with a new instance",
                savedAccessorsCacheRef, newAccessorsCache);
        assertNotSame("classMetaCache should be replaced with a new instance",
                savedClassMetaCacheRef, newClassMetaCache);

        // -----------------------------------------------------------------
        // Verify that the previously stored entries survived the replacement
        // -----------------------------------------------------------------
        assertTrue("New accessorsCache must contain the previously stored key",
                newAccessorsCache.containsKey(String.class));
        assertTrue("New classMetaCache must contain the previously stored key",
                newClassMetaCache.containsKey(String.class));
        assertEquals("Metadata map must be preserved after cache replacement",
                metaMap, newClassMetaCache.get(String.class));

        // -----------------------------------------------------------------
        // Verify that the lruSize field was updated correctly
        // -----------------------------------------------------------------
        Field lruSizeField = optionsClass.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = lruSizeField.getInt(options);
        assertEquals("lruSize should be set to the value passed to the builder", 5, actualLruSize);
    }
}
