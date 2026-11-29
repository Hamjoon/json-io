package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Type)} method of {@link MapResolver}.
 * The test verifies two scenarios:
 * <ul>
 *   <li>When the target map type provides a static factory method named {@code of},
 *       the resolver creates a new instance via that factory and copies the entries.</li>
 *   <li>When the target map type does not provide such a factory, the resolver falls back
 *       to returning the original map (or a compatible map) with the same entries.</li>
 * </ul>
 */
public class MapResolver_readWithFactoryIfExists_1_STest {

    // A map type that supplies a static factory method named "of".
    public static class WithFactory extends HashMap<String, String> {
        public static WithFactory of() {
            return new WithFactory();
        }
    }

    // A map type that does NOT supply a static factory method.
    public static class WithoutFactory extends HashMap<String, String> {
        // no factory method
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Prepare a source map with a couple of entries.
        Map<String, String> source = new HashMap<>();
        source.put("key1", "value1");
        source.put("key2", "value2");

        // Obtain the protected method via reflection.
        Method readMethod = MapResolver.class.getDeclaredMethod(
                "readWithFactoryIfExists", Object.class, Type.class);
        readMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Target type provides a static factory method named "of".
        // -----------------------------------------------------------------
        MapResolver resolverWithFactory = new MapResolver(
                new ReadOptions(),
                new ReferenceTracker(),
                new Converter()
        );

        Object resultWithFactory = readMethod.invoke(
                resolverWithFactory, source, WithFactory.class);

        // Verify that the returned object is an instance created by the factory.
        assertTrue("Result should be instance of WithFactory", resultWithFactory instanceof WithFactory);
        @SuppressWarnings("unchecked")
        Map<String, String> mapWithFactory = (Map<String, String>) resultWithFactory;

        // The map should contain the same entries as the source.
        assertEquals("Map size should match source size", source.size(), mapWithFactory.size());
        assertThat("Map should contain all source entries",
                mapWithFactory.entrySet(),
                Matchers.containsInAnyOrder(source.entrySet().toArray()));

        // -----------------------------------------------------------------
        // 2. Target type does NOT provide a static factory method.
        // -----------------------------------------------------------------
        MapResolver resolverWithoutFactory = new MapResolver(
                new ReadOptions(),
                new ReferenceTracker(),
                new Converter()
        );

        Object resultWithoutFactory = readMethod.invoke(
                resolverWithoutFactory, source, WithoutFactory.class);

        // Verify that the returned object is a map (fallback behavior).
        assertTrue("Result should be a Map", resultWithoutFactory instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, String> mapWithoutFactory = (Map<String, String>) resultWithoutFactory;

        // The map should also contain the same entries as the source.
        assertEquals("Map size should match source size", source.size(), mapWithoutFactory.size());
        assertThat("Map should contain all source entries",
                mapWithoutFactory.entrySet(),
                Matchers.containsInAnyOrder(source.entrySet().toArray()));
    }
}
