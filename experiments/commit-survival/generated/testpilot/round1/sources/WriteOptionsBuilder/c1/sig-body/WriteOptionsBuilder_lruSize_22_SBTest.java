package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_22_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Create the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to reach the private 'options' field inside the builder
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // -----------------------------------------------------------------
        // Access the internal caches and the lruSize field of the options object
        // -----------------------------------------------------------------
        Field accessorCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> accessorCache =
                (Map<Class<?>, List<Accessor>>) accessorCacheField.get(options);

        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> classMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);

        // -----------------------------------------------------------------
        // Populate the caches with dummy data
        // -----------------------------------------------------------------
        Accessor mockAccessor = Mockito.mock(Accessor.class);
        List<Accessor> accessorList = new ArrayList<>();
        accessorList.add(mockAccessor);
        accessorCache.put(String.class, accessorList);

        java.lang.reflect.Field intValueField = Integer.class.getDeclaredField("value");
        Map<String, java.lang.reflect.Field> intMeta = new HashMap<>();
        intMeta.put("value", intValueField);
        classMetaCache.put(Integer.class, intMeta);

        // Keep references to the original cache objects
        Map<Class<?>, List<Accessor>> originalAccessorCache = accessorCache;
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache = classMetaCache;

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        int newSize = 7;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // Verify that the lruSize field was updated
        // -----------------------------------------------------------------
        assertEquals("lruSize should be updated", newSize, lruSizeField.getInt(options));

        // -----------------------------------------------------------------
        // Retrieve the (potentially) new cache instances
        // -----------------------------------------------------------------
        Map<Class<?>, List<Accessor>> newAccessorCache =
                (Map<Class<?>, List<Accessor>>) accessorCacheField.get(options);
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // -----------------------------------------------------------------
        // The caches must be new instances (different objects) but must contain
        // the entries that were present before the call.
        // -----------------------------------------------------------------
        assertNotSame("Accessor cache should be replaced with a new instance",
                originalAccessorCache, newAccessorCache);
        assertNotSame("Class‑meta cache should be replaced with a new instance",
                originalClassMetaCache, newClassMetaCache);

        // Verify that the previously stored entries survived the replacement
        assertTrue("New accessor cache must contain the original entry",
                newAccessorCache.containsKey(String.class));
        assertEquals("Accessor list for String.class must be preserved",
                accessorList, newAccessorCache.get(String.class));

        assertTrue("New class‑meta cache must contain the original entry",
                newClassMetaCache.containsKey(Integer.class));
        assertEquals("Class‑meta map for Integer.class must be preserved",
                intMeta, newClassMetaCache.get(Integer.class));
    }
}
