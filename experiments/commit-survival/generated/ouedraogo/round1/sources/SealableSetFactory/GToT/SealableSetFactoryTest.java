package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.util.Set;

import static org.junit.Assert.*;

public class SealableSetFactoryTest {

    /**
     * Helper method that creates a minimal JsonReader and returns its internal Resolver.
     * The constructor {@code new JsonReader(ReadOptions)} creates a Resolver that can be used
     * for the tests without needing any real JSON input.
     */
    private Resolver createResolver() {
        // Use the simplest constructor – it builds an internal resolver ready for use.
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    /**
     * Basic functionality test – the factory should return a non‑null SealableSet
     * that is empty and of the correct type.
     */
    @Test
    public void testNewInstanceReturnsEmptySealableSet() {
        SealableSetFactory factory = new SealableSetFactory();
        Resolver resolver = createResolver();
        JsonObject jsonObject = new JsonObject();

        Object result = factory.newInstance(SealableSet.class, jsonObject, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableSet", result instanceof SealableSet);
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;
        assertTrue("Newly created SealableSet should be empty", set.isEmpty());
    }

    /**
     * Verify that the factory ignores the {@code Class<?> c} argument.
     * Supplying a class that is unrelated to SealableSet should still produce a SealableSet.
     */
    @Test
    public void testNewInstanceIgnoresClassArgument() {
        SealableSetFactory factory = new SealableSetFactory();
        Resolver resolver = createResolver();
        JsonObject jsonObject = new JsonObject();

        // Pass String.class – the factory should still create a SealableSet.
        Object result = factory.newInstance(String.class, jsonObject, resolver);

        assertNotNull(result);
        assertTrue(result instanceof SealableSet);
    }

    /**
     * Edge case – a {@code null} JsonObject is acceptable because the implementation
     * does not use it. The method should still create a valid SealableSet.
     */
    @Test
    public void testNewInstanceWithNullJsonObject() {
        SealableSetFactory factory = new SealableSetFactory();
        Resolver resolver = createResolver();

        Object result = factory.newInstance(SealableSet.class, null, resolver);

        assertNotNull("Result should not be null even when JsonObject is null", result);
        assertTrue(result instanceof SealableSet);
    }

    /**
     * Edge case – passing a {@code null} Resolver should cause a NullPointerException
     * because the factory attempts to call {@code resolver.getSealedSupplier()}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsException() {
        SealableSetFactory factory = new SealableSetFactory();
        JsonObject jsonObject = new JsonObject();

        // This should throw NPE.
        factory.newInstance(SealableSet.class, jsonObject, null);
    }

    /**
     * Verify that the SealableSet returned by the factory is created with the same
     * SealedSupplier instance that the Resolver supplies.  This checks that the
     * factory does not create a new supplier but forwards the resolver's one.
     *
     * Note: SealableSet exposes its supplier via the protected method
     * {@code getSealedSupplier()} in the real library.  Because we are not allowed
     * to use reflection or subclass, we test the observable behaviour:
     *   * Adding an element, sealing the set via the supplier, and then confirming
     *     that further modifications are prohibited.
     */
    @Test
    public void testSealableSetHonorsResolverSupplier() {
        SealableSetFactory factory = new SealableSetFactory();
        Resolver resolver = createResolver();
        JsonObject jsonObject = new JsonObject();

        @SuppressWarnings("unchecked")
        SealableSet<String> set = (SealableSet<String>) factory.newInstance(SealableSet.class, jsonObject, resolver);

        // The set should be mutable initially.
        set.add("first");
        assertEquals(1, set.size());

        // Seal the set using the resolver's supplier.
        resolver.getSealedSupplier().seal();

        // After sealing, attempts to modify should throw IllegalStateException.
        try {
            set.add("second");
            fail("Expected IllegalStateException after sealing the set");
        } catch (IllegalStateException expected) {
            // Expected path.
        }
    }
}
