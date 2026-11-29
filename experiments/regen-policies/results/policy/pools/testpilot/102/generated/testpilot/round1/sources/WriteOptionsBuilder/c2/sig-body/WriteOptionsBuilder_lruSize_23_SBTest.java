package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_23_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Class<?> optionsClass = options.getClass();

        // Grab the existing accessor cache and put a dummy entry in it
        Field accessorCacheField = optionsClass.getDeclaredField("accessorsCache");
        accessorCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> oldAccessorCache =
                (Map<Class<?>, List<Accessor>>) accessorCacheField.get(options);
        List<Accessor> dummyAccessorList = new ArrayList<>();
        oldAccessorCache.put(String.class, dummyAccessorList);

        // Grab the existing class‑meta cache and put a dummy entry in it
        Field classMetaCacheField = optionsClass.getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> oldClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);
        Map<String, java.lang.reflect.Field> dummyMetaMap = new HashMap<>();
        oldClassMetaCache.put(Integer.class, dummyMetaMap);

        // Remember the original cache objects for later comparison
        Map<?, ?> originalAccessorCache = oldAccessorCache;
        Map<?, ?> originalClassMetaCache = oldClassMetaCache;

        // Invoke the method under test
        builder.lruSize(3);

        // Verify that the lruSize field was updated
        Field lruSizeField = optionsClass.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int lruSize = (int) lruSizeField.get(options);
        assertEquals(3, lruSize);

        // Verify that new LRUCache instances were created
        Map<?, ?> newAccessorCache = (Map<?, ?>) accessorCacheField.get(options);
        Map<?, ?> newClassMetaCache = (Map<?, ?>) classMetaCacheField.get(options);
        assertNotSame("Accessor cache should be replaced with a new instance", originalAccessorCache, newAccessorCache);
        assertNotSame("Class‑meta cache should be replaced with a new instance", originalClassMetaCache, newClassMetaCache);

        // Verify that the new caches are of a type that contains "LRUCache" in its name
        assertTrue("Accessor cache should be an LRUCache",
                newAccessorCache.getClass().getSimpleName().contains("LRUCache"));
        assertTrue("Class‑meta cache should be an LRUCache",
                newClassMetaCache.getClass().getSimpleName().contains("LRUCache"));

        // Verify that the previously stored entries survived the cache replacement
        assertSame("Dummy accessor list should be retained after cache replacement",
                dummyAccessorList, newAccessorCache.get(String.class));
        assertSame("Dummy class‑meta map should be retained after cache replacement",
                dummyMetaMap, newClassMetaCache.get(Integer.class));
    }
}
