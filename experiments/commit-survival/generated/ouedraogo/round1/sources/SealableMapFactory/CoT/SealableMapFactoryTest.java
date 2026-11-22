package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.util.SealableMap;
import org.junit.Test;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;

public class SealableMapFactoryTest {

    /**
     * Helper method that creates a minimal JsonReader (and therefore a concrete Resolver)
     * suitable for the tests. The JsonReader is constructed over an empty JSON object
     * (“{}”) and default {@link ReadOptions}.
     */
    private JsonReader createJsonReader() {
        ByteArrayInputStream emptyJson = new ByteArrayInputStream("{}".getBytes());
        return new JsonReader(emptyJson, new ReadOptions());
    }

    /**
     * Extracted public methods from {@link SealableMapFactory}:
     *
     * <pre>
     * public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
     * </pre>
     *
     * The method returns a new {@link SealableMap} that is constructed with the
     * {@link com.cedarsoftware.io.SealedSupplier} supplied by the provided
     * {@link com.cedarsoftware.io.Resolver}.
     */

    /** ----------------------------------------------------------------------
     *  Basic functionality test
     *  ------------------------------------------------------------------- */
    @Test
    public void testNewInstanceCreatesSealableMap() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        JsonReader reader = createJsonReader();
        com.cedarsoftware.io.Resolver resolver = reader.getResolver();
        JsonObject dummyJsonObject = new JsonObject(); // not used by the factory
        Class<?> dummyClass = Object.class; // also not used

        // Act
        Object result = factory.newInstance(dummyClass, dummyJsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableMap", result instanceof SealableMap);
        @SuppressWarnings("unchecked")
        SealableMap<Object, Object> map = (SealableMap<Object, Object>) result;
        assertTrue("Newly created SealableMap should be empty", map.isEmpty());
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case: null Class argument
     *  ------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithNullClass() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        JsonReader reader = createJsonReader();
        com.cedarsoftware.io.Resolver resolver = reader.getResolver();
        JsonObject dummyJsonObject = new JsonObject();

        // Act
        Object result = factory.newInstance(null, dummyJsonObject, resolver);

        // Assert
        assertNotNull("Result should not be null when class argument is null", result);
        assertTrue("Result should still be a SealableMap", result instanceof SealableMap);
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case: null JsonObject argument
     *  ------------------------------------------------------------------- */
    @Test
    public void testNewInstanceWithNullJsonObject() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        JsonReader reader = createJsonReader();
        com.cedarsoftware.io.Resolver resolver = reader.getResolver();
        Class<?> dummyClass = Object.class;

        // Act
        Object result = factory.newInstance(dummyClass, null, resolver);

        // Assert
        assertNotNull("Result should not be null when JsonObject argument is null", result);
        assertTrue("Result should still be a SealableMap", result instanceof SealableMap);
    }

    /** ----------------------------------------------------------------------
     *  Edge‑case: null Resolver argument (expected NPE)
     *  ------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        JsonObject dummyJsonObject = new JsonObject();
        Class<?> dummyClass = Object.class;

        // Act – should throw NullPointerException because resolver is null
        factory.newInstance(dummyClass, dummyJsonObject, null);
    }

    /** ----------------------------------------------------------------------
     *  Additional sanity test – ensure the sealed supplier from the resolver
     *  is actually used by the created SealableMap.  The contract of
     *  {@link SealableMap} is that it becomes immutable after the supplier
     *  signals “sealed”.  We can verify that the map returned is *not* sealed
     *  immediately (the supplier is lazy), but that calling the supplier’s
     *  `seal()` method (if present) would affect the map.  Because the concrete
     *  implementation of SealedSupplier is not part of the public API we limit
     *  the test to checking that the map is mutable right after creation.
     *  ------------------------------------------------------------------- */
    @Test
    public void testSealableMapIsMutableAfterCreation() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        JsonReader reader = createJsonReader();
        com.cedarsoftware.io.Resolver resolver = reader.getResolver();
        JsonObject dummyJsonObject = new JsonObject();

        // Act
        @SuppressWarnings("unchecked")
        SealableMap<String, String> map = (SealableMap<String, String>) factory.newInstance(null, dummyJsonObject, resolver);

        // Assert – we should be able to put a value without an exception
        map.put("key", "value");
        assertEquals("value", map.get("key"));
        assertFalse("Map should not be sealed immediately after creation", map.isSealed());
    }
}
