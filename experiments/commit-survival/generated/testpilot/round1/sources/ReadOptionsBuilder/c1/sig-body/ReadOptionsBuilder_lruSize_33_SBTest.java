package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_33_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Create builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // Use reflection to reach the private 'options' field inside the builder
        // -----------------------------------------------------------------
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // -----------------------------------------------------------------
        // Access the internal caches and the lruSize field
        // -----------------------------------------------------------------
        Field injectorsCacheField = options.getClass().getDeclaredField("injectorsCache");
        injectorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Injector>> originalInjectorsCache =
                (Map<Class<?>, Map<String, Injector>>) injectorsCacheField.get(options);

        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);

        // -----------------------------------------------------------------
        // Populate the caches with dummy data
        // -----------------------------------------------------------------
        // injector cache entry
        Injector dummyInjector = org.mockito.Mockito.mock(Injector.class);
        Map<String, Injector> injectorInner = new HashMap<>();
        injectorInner.put("dummyInjector", dummyInjector);
        originalInjectorsCache.put(String.class, injectorInner);

        // class meta cache entry (use a real Field from String)
        java.lang.reflect.Field valueField = String.class.getDeclaredField("value");
        Map<String, java.lang.reflect.Field> metaInner = new HashMap<>();
        metaInner.put("value", valueField);
        originalClassMetaCache.put(String.class, metaInner);

        // Keep references to the original cache objects for later comparison
        Object originalInjectorsCacheInstance = originalInjectorsCache;
        Object originalClassMetaCacheInstance = originalClassMetaCache;

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        int newSize = 5;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // Verify that the lruSize field was updated
        // -----------------------------------------------------------------
        int actualLruSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the value passed to lruSize()", newSize, actualLruSize);

        // -----------------------------------------------------------------
        // Retrieve the (potentially new) caches after the call
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Injector>> newInjectorsCache =
                (Map<Class<?>, Map<String, Injector>>) injectorsCacheField.get(options);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // -----------------------------------------------------------------
        // The caches should be new instances (the builder creates fresh LRUCache objects)
        // -----------------------------------------------------------------
        assertNotSame("Injectors cache should be replaced with a new LRUCache instance",
                originalInjectorsCacheInstance, newInjectorsCache);
        assertNotSame("Class meta cache should be replaced with a new LRUCache instance",
                originalClassMetaCacheInstance, newClassMetaCache);

        // -----------------------------------------------------------------
        // The previously stored entries must still be present after the swap
        // -----------------------------------------------------------------
        assertTrue("Injectors cache must still contain the previously stored class key",
                newInjectorsCache.containsKey(String.class));
        Map<String, Injector> retrievedInjectorInner = newInjectorsCache.get(String.class);
        assertNotNull("Inner injector map must not be null", retrievedInjectorInner);
        assertTrue("Inner injector map must contain the previously stored injector",
                retrievedInjectorInner.containsKey("dummyInjector"));
        assertSame("Stored injector instance must be preserved",
                dummyInjector, retrievedInjectorInner.get("dummyInjector"));

        assertTrue("Class meta cache must still contain the previously stored class key",
                newClassMetaCache.containsKey(String.class));
        Map<String, java.lang.reflect.Field> retrievedMetaInner = newClassMetaCache.get(String.class);
        assertNotNull("Inner class meta map must not be null", retrievedMetaInner);
        assertTrue("Inner class meta map must contain the previously stored field",
                retrievedMetaInner.containsKey("value"));
        assertSame("Stored Field instance must be preserved",
                valueField, retrievedMetaInner.get("value"));
    }
}
