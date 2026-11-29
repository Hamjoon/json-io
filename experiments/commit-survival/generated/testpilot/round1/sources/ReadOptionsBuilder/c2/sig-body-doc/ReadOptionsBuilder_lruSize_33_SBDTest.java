package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_33_SBDTest {

    // simple dummy class used as a key in the caches
    private static class Dummy {
        public int value;
    }

    @Test
    public void testLruSize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a builder and reach into its private "options" field
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Class<?> optionsClass = options.getClass();

        // -----------------------------------------------------------------
        // 2. Populate the existing caches with known entries
        // -----------------------------------------------------------------
        // injectorsCache : Map<Class<?>, Map<String, Injector>>
        Field injectorsCacheField = optionsClass.getDeclaredField("injectorsCache");
        injectorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Injector>> originalInjectorsCache =
                (Map<Class<?>, Map<String, Injector>>) injectorsCacheField.get(options);

        Map<String, Injector> dummyInjectorMap = new HashMap<>();
        dummyInjectorMap.put("dummy", Mockito.mock(Injector.class));
        originalInjectorsCache.put(Dummy.class, dummyInjectorMap);

        // classMetaCache : Map<Class<?>, Map<String, java.lang.reflect.Field>>
        Field classMetaCacheField = optionsClass.getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> originalClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        Map<String, java.lang.reflect.Field> dummyFieldMap = new HashMap<>();
        dummyFieldMap.put("value", Dummy.class.getDeclaredField("value"));
        originalClassMetaCache.put(Dummy.class, dummyFieldMap);

        // Keep references to the original cache objects for later comparison
        Object originalInjectorsCacheInstance = originalInjectorsCache;
        Object originalClassMetaCacheInstance = originalClassMetaCache;

        // -----------------------------------------------------------------
        // 3. Invoke lruSize(int) to replace the caches with new LRUCache
        // -----------------------------------------------------------------
        int newSize = 7;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // 4. Verify that the internal lruSize field was updated
        // -----------------------------------------------------------------
        Field lruSizeField = optionsClass.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the value passed to lruSize()", newSize, actualLruSize);

        // -----------------------------------------------------------------
        // 5. Verify that new cache instances were created (different objects)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Injector>> newInjectorsCache =
                (Map<Class<?>, Map<String, Injector>>) injectorsCacheField.get(options);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        assertNotSame("injectorsCache should be replaced with a new instance", originalInjectorsCacheInstance, newInjectorsCache);
        assertNotSame("classMetaCache should be replaced with a new instance", originalClassMetaCacheInstance, newClassMetaCache);

        // -----------------------------------------------------------------
        // 6. Verify that the previously stored entries survived the replacement
        // -----------------------------------------------------------------
        assertTrue("injectorsCache must still contain the previously added entry",
                newInjectorsCache.containsKey(Dummy.class) &&
                newInjectorsCache.get(Dummy.class).containsKey("dummy"));

        assertTrue("classMetaCache must still contain the previously added entry",
                newClassMetaCache.containsKey(Dummy.class) &&
                newClassMetaCache.get(Dummy.class).containsKey("value"));
    }
}
