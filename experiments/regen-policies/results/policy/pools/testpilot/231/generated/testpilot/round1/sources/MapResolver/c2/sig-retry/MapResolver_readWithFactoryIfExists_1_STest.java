package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_readWithFactoryIfExists_1_STest {

    // Simple bean with a static factory method that accepts a Map
    public static class MyBean {
        public String value;

        private MyBean(String value) {
            this.value = value;
        }

        // Factory method that json‑io is expected to discover
        public static MyBean create(Map<String, Object> map) {
            return new MyBean((String) map.get("value"));
        }
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Prepare a map that will be passed to the factory
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", "factory‑created");

        // Resolve the factory method via reflection
        Method factoryMethod = MyBean.class.getDeclaredMethod("create", Map.class);
        assertNotNull(factoryMethod);

        // Create a concrete instance of MapResolver – it needs three collaborators.
        // The library provides default‑constructible implementations for all three.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Make the protected method accessible
        Method readWithFactoryIfExists = MapResolver.class
                .getDeclaredMethod("readWithFactoryIfExists", Object.class, Type.class);
        readWithFactoryIfExists.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) When a factory method exists, the resolver should invoke it and
        //    return the created object.
        // -----------------------------------------------------------------
        try (MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class)) {
            // Tell Injector to return our factory method for MyBean
            mockedInjector.when(() -> Injector.getFactoryMethodOrNull(MyBean.class))
                         .thenReturn(factoryMethod);

            Object result = readWithFactoryIfExists.invoke(resolver, sourceMap, MyBean.class);
            assertNotNull("Factory should have produced an instance", result);
            assertTrue("Result should be of type MyBean", result instanceof MyBean);
            MyBean bean = (MyBean) result;
            assertEquals("factory‑created", bean.value);
        }

        // -----------------------------------------------------------------
        // 2) When no factory method is found, the resolver should return null.
        // -----------------------------------------------------------------
        try (MockedStatic<Injector> mockedInjector = Mockito.mockStatic(Injector.class)) {
            // Simulate absence of a factory method
            mockedInjector.when(() -> Injector.getFactoryMethodOrNull(MyBean.class))
                         .thenReturn(null);

            Object result = readWithFactoryIfExists.invoke(resolver, sourceMap, MyBean.class);
            assertNull("Without a factory the method should return null", result);
        }
    }
}
