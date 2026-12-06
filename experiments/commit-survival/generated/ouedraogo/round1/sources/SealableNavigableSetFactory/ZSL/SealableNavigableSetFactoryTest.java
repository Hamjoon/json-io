package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.NavigableSet;

import static org.junit.Assert.*;

public class SealableNavigableSetFactoryTest {

    /**
     * Helper that creates a {@link Resolver} instance using the public {@link JsonReader}
     * API.  The resolver produced by {@link JsonReader#getResolver()} is a concrete
     * implementation supplied by the library, which allows us to avoid creating a
     * mock or a subclass of the abstract {@link Resolver} class.
     */
    private Resolver createResolver() throws Exception {
        // An empty JSON object is sufficient – the resolver does not need any data
        // to be instantiated.
        ByteArrayInputStream emptyJson = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(emptyJson);
        return reader.getResolver();
    }

    @Test
    public void testNewInstanceCreatesSealableNavigableSet() throws Exception {
        Resolver resolver = createResolver();

        // The factory under test.
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // The JsonObject argument is not used by the factory, but we still provide a
        // concrete instance to satisfy the method signature.
        JsonObject dummyJson = new JsonObject();

        // Call the factory method.
        Object result = factory.newInstance(SealableNavigableSet.class, dummyJson, resolver);

        // Verify the returned object is a SealableNavigableSet.
        assertTrue("Factory should return a SealableNavigableSet", result instanceof SealableNavigableSet);
        @SuppressWarnings("unchecked")
        SealableNavigableSet<Integer> set = (SealableNavigableSet<Integer>) result;

        // The set should be empty initially.
        assertTrue("Newly created set must be empty", set.isEmpty());

        // The set should behave like a normal NavigableSet before it is sealed.
        assertTrue("Adding an element should succeed before sealing", set.add(42));
        assertEquals("Set size should be 1 after adding an element", 1, set.size());
        assertTrue("Set should contain the added element", set.contains(42));

        // Verify that the internal sealed supplier used by the set is the same
        // instance supplied by the resolver.
        SealedSupplier resolverSupplier = resolver.getSealedSupplier();

        // The sealed supplier field in SealableNavigableSet is named "sealedSupplier".
        Field supplierField = SealableNavigableSet.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object fieldValue = supplierField.get(set);
        assertSame("SealedSupplier inside the set must be the resolver's supplier",
                resolverSupplier, fieldValue);

        // Seal the set using the public API (the class provides a `seal()` method).
        // If the method does not exist, the test will fail at compile time, alerting
        // us to adjust the test to the actual API.
        set.seal();

        // After sealing, any mutating operation must throw an IllegalStateException.
        try {
            set.add(99);
            fail("Expected IllegalStateException when adding to a sealed set");
        } catch (IllegalStateException ignored) {
            // Expected path.
        }
    }

    @Test
    public void testMultipleCallsReturnIndependentSets() throws Exception {
        Resolver resolver = createResolver();
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        JsonObject dummyJson = new JsonObject();

        SealableNavigableSet<Integer> set1 = (SealableNavigableSet<Integer>) factory.newInstance(null, dummyJson, resolver);
        SealableNavigableSet<Integer> set2 = (SealableNavigableSet<Integer>) factory.newInstance(null, dummyJson, resolver);

        // The two instances must be distinct objects.
        assertNotSame("Each call to newInstance should produce a new set instance", set1, set2);

        // Mutating one set must not affect the other.
        set1.add(1);
        assertTrue("set1 should contain its element", set1.contains(1));
        assertFalse("set2 must not contain element added to set1", set2.contains(1));
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrows() {
        // The factory does not guard against a null resolver; the constructor of
        // SealableNavigableSet will throw a NullPointerException when it receives
        // a null sealed supplier.
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();
        JsonObject dummyJson = new JsonObject();
        factory.newInstance(null, dummyJson, null);
    }

    @Test
    public void testFactoryIgnoresClassAndJsonObjectParameters() throws Exception {
        Resolver resolver = createResolver();
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Pass a completely unrelated class and a populated JsonObject.
        JsonObject json = new JsonObject();
        json.put("key", "value");

        Object result = factory.newInstance(String.class, json, resolver);
        assertTrue(result instanceof SealableNavigableSet);
    }

    /**
     * Utility to confirm that the returned object also implements {@link NavigableSet}
     * (the public contract of {@link SealableNavigableSet}).
     */
    @Test
    public void testResultImplementsNavigableSet() throws Exception {
        Resolver resolver = createResolver();
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();
        JsonObject dummy = new JsonObject();

        Object result = factory.newInstance(null, dummy, resolver);
        assertTrue("Result should implement NavigableSet", result instanceof NavigableSet);
    }
}
