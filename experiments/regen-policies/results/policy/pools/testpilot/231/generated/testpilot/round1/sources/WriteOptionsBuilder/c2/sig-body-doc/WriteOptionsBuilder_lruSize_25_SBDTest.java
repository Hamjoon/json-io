package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests the {@code WriteOptionsBuilder#lruSize(int)} method.
 */
public class WriteOptionsBuilder_lruSize_25_SBDTest {

    @Test
    public void testLruSize() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a builder and seed its internal caches with dummy data
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private caches inside the options object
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

        // Keep references to the original cache objects for later comparison
        Object originalAccessorsCacheInstance = originalAccessorsCache;
        Object originalClassMetaCacheInstance = originalClassMetaCache;

        // Populate the caches with a dummy entry each
        List<Accessor> dummyAccessorList = new ArrayList<>();
        Accessor dummyAccessor = Mockito.mock(Accessor.class);
        dummyAccessorList.add(dummyAccessor);
        originalAccessorsCache.put(String.class, dummyAccessorList);

        Map<String, java.lang.reflect.Field> dummyFieldMap = new HashMap<>();
        java.lang.reflect.Field valueField = String.class.getDeclaredField("value"); // private field of String
        dummyFieldMap.put("value", valueField);
        originalClassMetaCache.put(String.class, dummyFieldMap);

        // -----------------------------------------------------------------
        // Act – change the LRU size
        // -----------------------------------------------------------------
        int newSize = 5;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // Assert – verify internal state changes as expected
        // -----------------------------------------------------------------
        // Verify that the lruSize field inside options was updated
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the value passed to lruSize()", newSize, actualLruSize);

        // Retrieve the (potentially) new cache instances
        Map<Class<?>, List<Accessor>> newAccessorsCache =
                (Map<Class<?>, List<Accessor>>) accessorsCacheField.get(options);
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // The caches should be new objects (the builder replaces them)
        assertNotSame("Accessors cache should be replaced with a new instance", originalAccessorsCacheInstance, newAccessorsCache);
        assertNotSame("Class meta cache should be replaced with a new instance", originalClassMetaCacheInstance, newClassMetaCache);

        // The new caches must contain the entries we seeded before the call
        assertTrue("New accessors cache must retain previously stored entry",
                newAccessorsCache.containsKey(String.class) &&
                newAccessorsCache.get(String.class).contains(dummyAccessor));

        assertTrue("New class meta cache must retain previously stored entry",
                newClassMetaCache.containsKey(String.class) &&
                newClassMetaCache.get(String.class).containsKey("value") &&
                newClassMetaCache.get(String.class).get("value") == valueField);

        // Optionally verify that the new caches are instances of the internal LRUCache class
        // (the class name contains "LRUCache")
        assertThat("Accessors cache should be an LRUCache implementation",
                newAccessorsCache.getClass().getSimpleName(), Matchers.containsString("LRUCache"));
        assertThat("Class meta cache should be an LRUCache implementation",
                newClassMetaCache.getClass().getSimpleName(), Matchers.containsString("LRUCache"));
    }
}
