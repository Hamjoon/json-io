package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.util.NavigableMap;

import static org.junit.Assert.*;

public class SealableNavigableMapFactoryTest {

    /**
     * Helper to obtain a concrete Resolver instance from JsonReader.
     */
    private Resolver getResolver() {
        // JsonReader without an InputStream creates a resolver that can be used for factory tests.
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    /**
     * Helper to retrieve the SealedSupplier stored inside a SealableNavigableMap using reflection.
     * The actual field name is not part of the public API, so we locate the first field of type
     * SealedSupplier regardless of its name.
     */
    private SealedSupplier extractSealedSupplier(SealableNavigableMap<?, ?> map) throws Exception {
        for (Field f : map.getClass().getDeclaredFields()) {
            if (SealedSupplier.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (SealedSupplier) f.get(map);
            }
        }
        fail("Unable to locate SealedSupplier field inside SealableNavigableMap");
        return null; // unreachable
    }

    @Test
    public void testNewInstanceCreatesSealableNavigableMap() throws Exception {
        Resolver resolver = getResolver();
        SealedSupplier resolverSupplier = resolver.getSealedSupplier();

        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        JsonObject dummyJson = new JsonObject(); // content not used by factory

        Object result = factory.newInstance(SealableNavigableMap.class, dummyJson, resolver);

        // Verify the returned object is a SealableNavigableMap
        assertNotNull("Factory returned null", result);
        assertTrue("Factory should return a SealableNavigableMap",
                result instanceof SealableNavigableMap);

        @SuppressWarnings("unchecked")
        SealableNavigableMap<String, Integer> map = (SealableNavigableMap<String, Integer>) result;

        // Verify that the map is initially empty and behaves like a regular NavigableMap
        assertTrue("New map should be empty", map.isEmpty());
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(1), map.get("one"));
        assertEquals("Map size should be 2 after two puts", 2, map.size());

        // Verify that the sealed supplier inside the map is the same instance supplied by the resolver
        SealedSupplier mapSupplier = extractSealedSupplier(map);
        assertSame("SealedSupplier inside the map must be the resolver's supplier",
                resolverSupplier, mapSupplier);
    }

    @Test
    public void testNewInstanceWithNullJsonObject() throws Exception {
        Resolver resolver = getResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // Pass null for JsonObject – the factory does not use it, so it should not fail.
        Object result = factory.newInstance(SealableNavigableMap.class, null, resolver);
        assertNotNull("Result should not be null when JsonObject is null", result);
        assertTrue(result instanceof SealableNavigableMap);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        JsonObject dummyJson = new JsonObject();

        // Resolver is null – the implementation calls resolver.getSealedSupplier(),
        // which should result in a NullPointerException.
        factory.newInstance(SealableNavigableMap.class, dummyJson, null);
    }

    @Test
    public void testReturnedMapIsNavigable() throws Exception {
        Resolver resolver = getResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        JsonObject dummyJson = new JsonObject();

        @SuppressWarnings("unchecked")
        SealableNavigableMap<Integer, String> map =
                (SealableNavigableMap<Integer, String>) factory.newInstance(SealableNavigableMap.class, dummyJson, resolver);

        // Populate map with unordered keys and verify natural ordering via NavigableMap methods
        map.put(30, "thirty");
        map.put(10, "ten");
        map.put(20, "twenty");

        // firstKey should be the smallest key (10)
        assertEquals(Integer.valueOf(10), map.firstKey());

        // lastKey should be the largest key (30)
        assertEquals(Integer.valueOf(30), map.lastKey());

        // lower, higher, floor, ceiling checks
        assertEquals(Integer.valueOf(10), map.lowerKey(20));
        assertEquals(Integer.valueOf(20), map.higherKey(10));
        assertEquals(Integer.valueOf(20), map.floorKey(20));
        assertEquals(Integer.valueOf(20), map.ceilingKey(20));
    }

    @Test
    public void testMapRemainsModifiableBeforeSealing() throws Exception {
        Resolver resolver = getResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        JsonObject dummyJson = new JsonObject();

        @SuppressWarnings("unchecked")
        SealableNavigableMap<String, String> map =
                (SealableNavigableMap<String, String>) factory.newInstance(SealableNavigableMap.class, dummyJson, resolver);

        // Normal modification should work
        map.put("key1", "value1");
        assertEquals("value1", map.get("key1"));

        // Remove should also work
        map.remove("key1");
        assertFalse("Map should not contain key after removal", map.containsKey("key1"));
    }
}
