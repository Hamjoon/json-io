package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_25_SBTest {

    // a simple dummy class used for populating the caches
    private static class Dummy {
        public int dummyField;
    }

    @Test
    public void testLruSize() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a builder and manually populate its internal caches
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // ---- populate accessorsCache -------------------------------------------------
        // access the private cache map
        Field accessorsCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> originalAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);

        // keep a reference to the original map for later comparison
        Map<Class<?>, List<Accessor>> beforeAccessorsCacheRef = originalAccessorsCache;

        // create a dummy accessor and put it into the cache
        Accessor dummyAccessor = Mockito.mock(Accessor.class);
        List<Accessor> accessorList = new ArrayList<>();
        accessorList.add(dummyAccessor);
        originalAccessorsCache.put(Dummy.class, accessorList);

        // ---- populate classMetaCache -------------------------------------------------
        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // keep a reference to the original map for later comparison
        Map<Class<?>, Map<String, java.lang.reflect.Field>> beforeClassMetaCacheRef = originalClassMetaCache;

        // create a field map for Dummy and put it into the cache
        java.lang.reflect.Field dummyField = Dummy.class.getDeclaredField("dummyField");
        Map<String, java.lang.reflect.Field> fieldMap = new HashMap<>();
        fieldMap.put("dummyField", dummyField);
        originalClassMetaCache.put(Dummy.class, fieldMap);

        // -----------------------------------------------------------------
        // Act – change the LRU size
        // -----------------------------------------------------------------
        int newSize = 7;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // Assert – verify that the internal state reflects the new size
        // -----------------------------------------------------------------
        // 1. lruSize field updated
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the value passed to lruSize()", newSize, actualLruSize);

        // 2. accessorsCache replaced with a new instance but still contains the entry
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> afterAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        assertNotSame("accessorsCache should be replaced with a new LRUCache instance",
                beforeAccessorsCacheRef, afterAccessorsCache);
        assertTrue("New accessorsCache must still contain the previously stored entry",
                afterAccessorsCache.containsKey(Dummy.class));
        assertEquals("The stored accessor list size must be preserved",
                1, afterAccessorsCache.get(Dummy.class).size());
        assertSame("The stored accessor instance must be the same as before",
                dummyAccessor, afterAccessorsCache.get(Dummy.class).get(0));

        // 3. classMetaCache replaced with a new instance but still contains the entry
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> afterClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);
        assertNotSame("classMetaCache should be replaced with a new LRUCache instance",
                beforeClassMetaCacheRef, afterClassMetaCache);
        assertTrue("New classMetaCache must still contain the previously stored entry",
                afterClassMetaCache.containsKey(Dummy.class));
        assertEquals("The stored field map must contain the dummy field",
                dummyField, afterClassMetaCache.get(Dummy.class).get("dummyField"));
    }
}
