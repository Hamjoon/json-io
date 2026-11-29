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

    // simple class used for dummy field/accessor entries
    private static class Dummy {
        public int x;
    }

    @Test
    public void testLruSize() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a builder and seed its internal caches with data
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Class<?> optionsClass = options.getClass();

        // obtain the two cache fields
        Field accessorsCacheField = optionsClass.getDeclaredField("accessorsCache");
        accessorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> accessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);

        Field classMetaCacheField = optionsClass.getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> classMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // put a dummy accessor entry
        Class<?> dummyClass = Dummy.class;
        Accessor mockAccessor = Mockito.mock(Accessor.class);
        List<Accessor> accessorList = new ArrayList<>();
        accessorList.add(mockAccessor);
        accessorsCache.put(dummyClass, accessorList);

        // put a dummy field entry
        java.lang.reflect.Field dummyField = Dummy.class.getDeclaredField("x");
        Map<String, java.lang.reflect.Field> fieldMap = new HashMap<>();
        fieldMap.put("x", dummyField);
        classMetaCache.put(dummyClass, fieldMap);

        // keep references to the original cache objects
        Map<Class<?>, List<Accessor>> originalAccessorsCache = accessorsCache;
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache = classMetaCache;

        // -----------------------------------------------------------------
        // Act – change the LRU size
        // -----------------------------------------------------------------
        WriteOptionsBuilder returned = builder.lruSize(7);

        // -----------------------------------------------------------------
        // Assert – builder is fluent, size field updated, caches replaced but
        //          still contain the original entries
        // -----------------------------------------------------------------
        assertSame("Builder should return itself for fluent API", builder, returned);

        // verify the internal lruSize field was updated
        Field lruSizeField = optionsClass.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int lruSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the supplied value", 7, lruSize);

        // fetch the new cache instances
        Map<Class<?>, List<Accessor>> newAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // the caches must be new objects (the builder creates fresh LRUCache instances)
        assertNotSame("Accessors cache should be replaced with a new instance", originalAccessorsCache, newAccessorsCache);
        assertNotSame("Class meta cache should be replaced with a new instance", originalClassMetaCache, newClassMetaCache);

        // but they must still contain the entries we seeded earlier
        assertTrue("New accessors cache must contain the dummy class entry", newAccessorsCache.containsKey(dummyClass));
        assertEquals("Accessor list size must be preserved", 1, newAccessorsCache.get(dummyClass).size());

        assertTrue("New class meta cache must contain the dummy class entry", newClassMetaCache.containsKey(dummyClass));
        assertTrue("Field map must contain the dummy field", newClassMetaCache.get(dummyClass).containsKey("x"));
    }
}
