package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_readWithFactoryIfExists_1_STest {

    // A simple Map subclass that provides a static factory method named "create"
    public static class MyMap extends HashMap<String, Integer> {
        public static MyMap create() {
            MyMap m = new MyMap();
            m.put("factory", 1);
            return m;
        }
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Prepare a regular map that would normally be returned if no factory is found
        Map<String, Integer> original = new HashMap<>();
        original.put("original", 42);

        // Instantiate the resolver – it requires three arguments.
        // The library provides default‑constructible implementations for these.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Use reflection to access the protected method
        Method readWithFactoryIfExists = MapResolver.class
                .getDeclaredMethod("readWithFactoryIfExists", Object.class, Type.class);
        readWithFactoryIfExists.setAccessible(true);

        // 1️⃣ When a factory method exists, the resolver should invoke it and return its result
        Object resultWithFactory = readWithFactoryIfExists.invoke(resolver, original, MyMap.class);
        assertTrue("Result should be an instance of MyMap when a factory exists", resultWithFactory instanceof MyMap);
        MyMap factoryMap = (MyMap) resultWithFactory;
        // The map returned by the factory should contain the entry added inside the factory method
        assertEquals("Factory map should contain the entry added by the factory method", Integer.valueOf(1), factoryMap.get("factory"));
        // It should NOT contain the original entry (the factory creates a fresh instance)
        assertNull("Factory map should not contain the original entry", factoryMap.get("original"));

        // 2️⃣ When no factory method exists for the target type, the original map should be returned unchanged
        Object resultWithoutFactory = readWithFactoryIfExists.invoke(resolver, original, HashMap.class);
        assertSame("When no factory exists, the original map should be returned", original, resultWithoutFactory);
    }
}
