package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#lruSize(int)}.
 */
public class WriteOptionsBuilder_lruSize_23_SBDTest {

    /** Simple class used for testing the class‑meta cache without hitting JDK module restrictions. */
    private static class Dummy {
        public int value;
    }

    @Test
    public void testLruSize() throws Exception {
        // Create a builder and obtain its private "options" field via reflection
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // --------------------------------------------------------------------
        // 1. Prepare the internal caches with known entries
        // --------------------------------------------------------------------
        // Access the private "options" object inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private caches inside the options object
        Field accessorsCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, List<Accessor>> oldAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);

        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Field>> oldClassMetaCache =
                (Map<Class<?>, Map<String, Field>>) classMetaCacheField.get(options);

        // Populate the caches with dummy data
        Accessor mockAccessor = Mockito.mock(Accessor.class);
        oldAccessorsCache.put(String.class, java.util.Collections.singletonList(mockAccessor));

        Field dummyValueField = Dummy.class.getDeclaredField("value");
        dummyValueField.setAccessible(true);
        oldClassMetaCache.put(Dummy.class,
                java.util.Collections.singletonMap("value", dummyValueField));

        // Keep references to the original cache objects for later comparison
        Map<Class<?>, List<Accessor>> originalAccessorsCache = oldAccessorsCache;
        Map<Class<?>, Map<String, Field>> originalClassMetaCache = oldClassMetaCache;

        // --------------------------------------------------------------------
        // 2. Invoke the method under test
        // --------------------------------------------------------------------
        int newSize = 3;
        builder.lruSize(newSize);

        // --------------------------------------------------------------------
        // 3. Verify that the internal state has been updated correctly
        // --------------------------------------------------------------------
        // Verify that the lruSize field was set
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated", newSize, actualSize);

        // Verify that new cache instances have been created (not the same as before)
        Map<Class<?>, List<Accessor>> newAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        Map<Class<?>, Map<String, Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, Field>>) classMetaCacheField.get(options);

        assertNotSame("Accessors cache should be replaced with a new instance",
                originalAccessorsCache, newAccessorsCache);
        assertNotSame("Class meta cache should be replaced with a new instance",
                originalClassMetaCache, newClassMetaCache);

        // Verify that the new caches retain the previously stored entries
        List<Accessor> retainedAccessors = newAccessorsCache.get(String.class);
        assertNotNull("Retained accessor list should not be null", retainedAccessors);
        assertThat(retainedAccessors, hasItem(mockAccessor));

        Map<String, Field> retainedMeta = newClassMetaCache.get(Dummy.class);
        assertNotNull("Retained class meta map should not be null", retainedMeta);
        assertThat(retainedMeta.keySet(), hasItem("value"));
        assertSame("Retained field should be the same instance",
                dummyValueField, retainedMeta.get("value"));

        // Verify that the cache implementations are LRUCache (by class name)
        String accessorsCacheClassName = newAccessorsCache.getClass().getSimpleName();
        String classMetaCacheClassName = newClassMetaCache.getClass().getSimpleName();
        assertThat("Accessors cache should be an LRUCache",
                accessorsCacheClassName, containsString("LRUCache"));
        assertThat("Class meta cache should be an LRUCache",
                classMetaCacheClassName, containsString("LRUCache"));
    }
}
