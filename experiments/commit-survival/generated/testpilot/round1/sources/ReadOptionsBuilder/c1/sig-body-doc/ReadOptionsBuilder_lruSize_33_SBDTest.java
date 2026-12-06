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

    @Test
    public void testLruSize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a builder and obtain its internal "options" object via reflection.
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // The builder holds a private field named "options".  Grab it.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // -----------------------------------------------------------------
        // 2. Populate the existing caches with a known entry so we can verify
        //    that the entry survives the lruSize() call.
        // -----------------------------------------------------------------
        // injectorsCache : Map<Class<?>, Map<String, Injector>>
        Field injectorsCacheField = options.getClass().getDeclaredField("injectorsCache");
        injectorsCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Injector>> injectorsCache =
                (Map<Class<?>, Map<String, Injector>>) injectorsCacheField.get(options);

        // classMetaCache : Map<Class<?>, Map<String, java.lang.reflect.Field>>
        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> classMetaCache =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) classMetaCacheField.get(options);

        // Insert a dummy entry into each cache.
        Injector dummyInjector = Mockito.mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("dummy", dummyInjector);
        injectorsCache.put(String.class, injectorMap);

        java.lang.reflect.Field dummyField = String.class.getDeclaredField("value");
        Map<String, java.lang.reflect.Field> fieldMap = new HashMap<>();
        fieldMap.put("value", dummyField);
        classMetaCache.put(String.class, fieldMap);

        // Keep references to the original cache objects for later comparison.
        Object originalInjectorsCache = injectorsCache;
        Object originalClassMetaCache = classMetaCache;

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        int newSize = 3;
        builder.lruSize(newSize);

        // -----------------------------------------------------------------
        // 4. Verify that the internal lruSize field was updated.
        // -----------------------------------------------------------------
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);
        assertEquals("lruSize should be updated to the value passed to lruSize()", newSize, actualSize);

        // -----------------------------------------------------------------
        // 5. Verify that new cache instances were created (different identity)
        //    and that they still contain the previously inserted entries.
        // -----------------------------------------------------------------
        Object newInjectorsCache = injectorsCacheField.get(options);
        Object newClassMetaCache = classMetaCacheField.get(options);

        assertNotSame("injectorsCache should be replaced with a new LRUCache instance",
                originalInjectorsCache, newInjectorsCache);
        assertNotSame("classMetaCache should be replaced with a new LRUCache instance",
                originalClassMetaCache, newClassMetaCache);

        // The new caches must still contain the entry we added before the call.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Injector>> newInjectorsCacheTyped =
                (Map<Class<?>, Map<String, Injector>>) newInjectorsCache;
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaCacheTyped =
                (Map<Class<?>, Map<String, java.lang.reflect.Field>>) newClassMetaCache;

        assertTrue("injectorsCache must retain previously added entry after lruSize()",
                newInjectorsCacheTyped.containsKey(String.class) &&
                newInjectorsCacheTyped.get(String.class).containsKey("dummy"));

        assertTrue("classMetaCache must retain previously added entry after lruSize()",
                newClassMetaCacheTyped.containsKey(String.class) &&
                newClassMetaCacheTyped.get(String.class).containsKey("value"));
    }
}
