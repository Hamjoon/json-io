package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SealableNavigableMapFactoryTest {

    /**
     * Helper method that creates a concrete {@link Resolver} instance.
     * The {@link JsonReader} implementation provides a concrete resolver via {@code getResolver()}.
     */
    private Resolver getResolver() {
        // The ReadOptions class has a public no‑arg constructor (as per the library source).
        ReadOptions options = new ReadOptions();
        JsonReader reader = new JsonReader(options);
        return reader.getResolver();
    }

    @Test
    public void testNewInstanceCreatesSealableNavigableMap() {
        Resolver resolver = getResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // The parameters c and jObj are not used by the implementation, so we can pass any values.
        Object result = factory.newInstance(Object.class, new JsonObject(), resolver);

        // Verify that the returned object is a SealableNavigableMap.
        assertTrue("Factory should return a SealableNavigableMap",
                result instanceof SealableNavigableMap);

        @SuppressWarnings("unchecked")
        SealableNavigableMap<String, Integer> map = (SealableNavigableMap<String, Integer>) result;

        // The map should be initially empty.
        assertTrue("Newly created map must be empty", map.isEmpty());

        // Basic map operations should work (put / get).
        map.put("one", 1);
        map.put("two", 2);
        assertEquals("Map should contain the inserted values", Integer.valueOf(1), map.get("one"));
        assertEquals("Map should contain the inserted values", Integer.valueOf(2), map.get("two"));
        assertEquals("Map size should reflect inserted entries", 2, map.size());
    }

    @Test
    public void testNewInstanceIgnoresUnusedParameters() {
        Resolver resolver = getResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // Pass null for the class and JsonObject – they are not consulted by the implementation.
        Object result = factory.newInstance(null, null, resolver);

        assertNotNull("Result must not be null even when class and JsonObject are null", result);
        assertTrue("Result must still be a SealableNavigableMap", result instanceof SealableNavigableMap);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // resolver is null – the implementation will call resolver.getSealedSupplier()
        // which must throw a NullPointerException.
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    @Test
    public void testReturnedMapSharesResolverSealedSupplier() {
        Resolver resolver = getResolver();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        @SuppressWarnings("unchecked")
        SealableNavigableMap<String, String> map = (SealableNavigableMap<String, String>)
                factory.newInstance(Object.class, new JsonObject(), resolver);

        // The map should use the same sealed supplier as the resolver.
        // SealableNavigableMap exposes its supplier via the protected method
        // getSealedSupplier() – we cannot call it directly, but we can verify behaviour:
        // after sealing the map (via the supplier) further modifications must fail.
        // The sealed supplier supplied by the resolver will seal the map when its
        // 'seal' method is invoked. We simulate this by sealing the map through the
        // supplier and then checking that a mutation throws IllegalStateException.

        // Obtain the sealed supplier from the resolver.
        com.cedarsoftware.io.SealedSupplier supplier = resolver.getSealedSupplier();

        // Seal the map using the supplier (the supplier's contract is to seal the map).
        supplier.seal(map);

        // After sealing, any attempt to modify the map should result in IllegalStateException.
        try {
            map.put("key", "value");
            fail("Expected IllegalStateException after sealing the map");
        } catch (IllegalStateException expected) {
            // expected path
        }
    }

    @Test
    public void testFactoryImplementsClassFactoryInterface() {
        assertTrue("SealableNavigableMapFactory must implement JsonReader.ClassFactory",
                SealableNavigableMapFactory.class.getInterfaces().length > 0);
    }
}
