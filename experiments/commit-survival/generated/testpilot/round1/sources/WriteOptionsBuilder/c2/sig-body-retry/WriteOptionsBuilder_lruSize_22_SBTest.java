package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_22_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange – create a builder and seed its internal caches with known data
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private cache fields inside the options object
        Field accessorCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> originalAccessorCache =
                (Map<Class<?>, List<Accessor>>) accessorCacheField.get(options);

        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // Populate the caches with dummy data
        class Dummy {
            // a field that we can reflectively obtain
            public int dummyField;
        }
        Accessor dummyAccessor = Mockito.mock(Accessor.class);
        originalAccessorCache.put(Dummy.class, Collections.singletonList(dummyAccessor));

        java.lang.reflect.Field dummyField = Dummy.class.getDeclaredField("dummyField");
        Map<String, java.lang.reflect.Field> fieldMap = new HashMap<>();
        fieldMap.put("dummyField", dummyField);
        originalClassMetaCache.put(Dummy.class, fieldMap);

        // Capture the original cache instances for later comparison
        Object originalAccessorCacheInstance = accessorCacheField.get(options);
        Object originalClassMetaCacheInstance = classMetaCacheField.get(options);

        // Act – change the LRU size
        int newSize = 42;
        builder.lruSize(newSize);

        // Assert – the lruSize field inside options is updated
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        assertEquals("LRU size should be updated", newSize, lruSizeField.getInt(options));

        // Retrieve the (potentially new) caches
        Object newAccessorCacheInstance = accessorCacheField.get(options);
        Object newClassMetaCacheInstance = classMetaCacheField.get(options);

        // The cache objects must be new (different references)
        assertNotSame("Accessor cache should be replaced with a new instance",
                originalAccessorCacheInstance, newAccessorCacheInstance);
        assertNotSame("Class meta cache should be replaced with a new instance",
                originalClassMetaCacheInstance, newClassMetaCacheInstance);

        // The new caches must still contain the previously stored entries
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> newAccessorCache =
                (Map<Class<?>, List<Accessor>>) newAccessorCacheInstance;
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) newClassMetaCacheInstance;

        assertTrue("Accessor cache must retain previous entry",
                newAccessorCache.containsKey(Dummy.class) &&
                newAccessorCache.get(Dummy.class).contains(dummyAccessor));

        assertTrue("Class meta cache must retain previous entry",
                newClassMetaCache.containsKey(Dummy.class) &&
                newClassMetaCache.get(Dummy.class).containsKey("dummyField") &&
                newClassMetaCache.get(Dummy.class).get("dummyField") == dummyField);
    }
}
