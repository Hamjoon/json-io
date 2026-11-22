package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.NavigableMap;

import static org.junit.Assert.*;

public class SealableNavigableMapFactoryTest {

    /**
     * Helper method that creates a {@link JsonReader} with an empty JSON object
     * and returns its {@link Resolver}. The resolver is fully initialised by
     * the {@code JsonReader} constructor, so we can safely use it in the tests
     * without having to subclass or mock any library abstract classes.
     */
    private Resolver getResolverFromReader() throws Exception {
        // Minimal valid JSON object – the reader expects a stream of UTF‑8 bytes.
        String emptyJson = "{}";
        InputStream in = new ByteArrayInputStream(emptyJson.getBytes("UTF-8"));
        JsonReader reader = new JsonReader(in);
        // The resolver is created inside the JsonReader constructor.
        return reader.getResolver();
    }

    @Test
    public void testNewInstanceCreatesSealableNavigableMap() throws Exception {
        Resolver resolver = getResolverFromReader();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        Object result = factory.newInstance(SealableNavigableMap.class, new JsonObject(), resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be a SealableNavigableMap",
                result instanceof SealableNavigableMap);
        // The concrete type also implements NavigableMap, verify that contract.
        assertTrue("Result must also be a NavigableMap",
                result instanceof NavigableMap);
    }

    @Test
    public void testReturnedMapIsInitiallyEmpty() throws Exception {
        Resolver resolver = getResolverFromReader();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> map = (NavigableMap<String, Integer>)
                factory.newInstance(SealableNavigableMap.class, new JsonObject(), resolver);

        assertTrue("Newly created map must be empty", map.isEmpty());
        assertEquals("Size of a new map must be zero", 0, map.size());
    }

    @Test
    public void testMapPutAndGetBehaviour() throws Exception {
        Resolver resolver = getResolverFromReader();
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        @SuppressWarnings("unchecked")
        NavigableMap<String, String> map = (NavigableMap<String, String>)
                factory.newInstance(SealableNavigableMap.class, new JsonObject(), resolver);

        // Insert a few entries
        map.put("alpha", "A");
        map.put("beta", "B");
        map.put("gamma", "C");

        assertEquals("Map should contain three entries", 3, map.size());
        assertEquals("Value for key 'alpha' must match", "A", map.get("alpha"));
        assertEquals("Value for key 'beta' must match", "B", map.get("beta"));
        assertEquals("Value for key 'gamma' must match", "C", map.get("gamma"));
        assertNull("Non‑existent key should return null", map.get("delta"));
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();
        // Passing null resolver should cause a NullPointerException because the
        // implementation dereferences resolver.getSealedSupplier().
        factory.newInstance(SealableNavigableMap.class, new JsonObject(), null);
    }
}
