package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Class<?>)} method of {@link MapResolver}.
 * The test defines a custom map type with a static factory method and verifies that the resolver
 * uses that factory to create the map instance. It also checks the fallback behaviour when no
 * suitable factory method exists.
 */
public class MapResolver_readWithFactoryIfExists_1_STest {

    // A simple custom map that provides a static factory method "of" taking a Map.
    public static class MyMap extends HashMap<String, Integer> {
        private static final long serialVersionUID = 1L;

        public MyMap() { super(); }

        public static MyMap of(Map<String, Integer> source) {
            MyMap m = new MyMap();
            m.putAll(source);
            return m;
        }
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Prepare a source map with sample data.
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);

        // Instantiate the resolver with the required constructor arguments.
        ReadOptions options = new ReadOptions();
        ReferenceTracker tracker = new ReferenceTracker();
        Converter converter = new Converter();          // default constructor is sufficient
        MapResolver resolver = new MapResolver(options, tracker, converter);

        // 1️⃣  When the target type defines a suitable static factory method,
        //     the resolver should invoke it and return the created instance.
        Object resultWithFactory = resolver.readWithFactoryIfExists(source, MyMap.class);
        assertNotNull("Factory should have been used and returned a non‑null object", resultWithFactory);
        assertTrue("Result should be an instance of MyMap", resultWithFactory instanceof MyMap);
        MyMap myMapResult = (MyMap) resultWithFactory;
        assertEquals("Result map should contain the same entries as the source", source, myMapResult);

        // 2️⃣  When the target type does NOT provide a compatible factory method,
        //     the resolver should return null (indicating that the caller should fall back
        //     to the default map creation logic).
        Object resultWithoutFactory = resolver.readWithFactoryIfExists(source, java.util.TreeMap.class);
        assertNull("No factory exists for TreeMap, so the method should return null", resultWithoutFactory);
    }
}
