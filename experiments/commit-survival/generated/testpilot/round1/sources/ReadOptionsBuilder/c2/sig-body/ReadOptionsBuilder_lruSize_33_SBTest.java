package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_33_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Create a builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Prepare dummy injector cache entry
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("dummy", Mockito.mock(Injector.class));
        Map<Class<?>, Map<String, Injector>> injectorCache = new HashMap<>();
        injectorCache.put(String.class, injectorMap);

        // Prepare dummy class‑meta cache entry (use Object for Field placeholder)
        Map<String, java.lang.reflect.Field> fieldMap = new HashMap<>();
        fieldMap.put("dummyField", String.class.getDeclaredField("value"));
        Map<Class<?>, Map<String, java.lang.reflect.Field>> classMetaCache = new HashMap<>();
        classMetaCache.put(String.class, fieldMap);

        // Inject the prepared caches into the options object
        Field injectorsCacheField = options.getClass().getDeclaredField("injectorsCache");
        injectorsCacheField.setAccessible(true);
        injectorsCacheField.set(options, injectorCache);

        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        classMetaCacheField.set(options, classMetaCache);

        // Capture the original cache instances for later comparison
        Object originalInjectorsCache = injectorsCacheField.get(options);
        Object originalClassMetaCache = classMetaCacheField.get(options);

        // Invoke the method under test
        int newSize = 7;
        builder.lruSize(newSize);

        // Verify that the lruSize field was updated
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        assertEquals(newSize, lruSizeField.getInt(options));

        // Verify that new cache instances were created (different objects)
        Object newInjectorsCache = injectorsCacheField.get(options);
        Object newClassMetaCache = classMetaCacheField.get(options);
        assertNotSame("injectorsCache should be replaced with a new instance", originalInjectorsCache, newInjectorsCache);
        assertNotSame("classMetaCache should be replaced with a new instance", originalClassMetaCache, newClassMetaCache);

        // Verify that the new caches still contain the original entries
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Injector>> newInjectorsMap = (Map<Class<?>, Map<String, Injector>>) newInjectorsCache;
        assertTrue("new injectorsCache must contain the original key", newInjectorsMap.containsKey(String.class));
        assertTrue("new injectorsCache must contain the original inner map entry",
                newInjectorsMap.get(String.class).containsKey("dummy"));

        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, java.lang.reflect.Field>> newClassMetaMap = (Map<Class<?>, Map<String, java.lang.reflect.Field>>) newClassMetaCache;
        assertTrue("new classMetaCache must contain the original key", newClassMetaMap.containsKey(String.class));
        assertTrue("new classMetaCache must contain the original inner map entry",
                newClassMetaMap.get(String.class).containsKey("dummyField"));

        // Verify that the new caches are of a type that looks like an LRUCache
        String injectorsCacheClassName = newInjectorsCache.getClass().getSimpleName();
        String classMetaCacheClassName = newClassMetaCache.getClass().getSimpleName();
        assertTrue("injectorsCache should be an LRUCache implementation", injectorsCacheClassName.toLowerCase().contains("lrucache"));
        assertTrue("classMetaCache should be an LRUCache implementation", classMetaCacheClassName.toLowerCase().contains("lrucache"));
    }
}
