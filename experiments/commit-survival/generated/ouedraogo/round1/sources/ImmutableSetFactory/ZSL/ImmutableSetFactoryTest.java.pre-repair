package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImmutableSetFactoryTest {

    /**
     * Helper method to obtain a concrete {@link Resolver} instance from a {@link JsonReader}.
     */
    private Resolver getResolver() {
        // JsonReader has a constructor that only needs ReadOptions and will create an internal Resolver.
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    @Test
    public void testNewInstanceReturnsSealableSet() {
        Resolver resolver = getResolver();
        ImmutableSetFactory factory = new ImmutableSetFactory();

        // The factory ignores the class and JsonObject arguments, so we can safely pass null.
        Object result = factory.newInstance(Object.class, null, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableSet",
                result instanceof SealableSet);
    }

    @Test
    public void testSealableSetIsInitiallyEmpty() {
        Resolver resolver = getResolver();
        ImmutableSetFactory factory = new ImmutableSetFactory();

        @SuppressWarnings("unchecked")
        SealableSet<Object> set = (SealableSet<Object>) factory.newInstance(Object.class, null, resolver);

        assertTrue("Newly created SealableSet should be empty", set.isEmpty());
        assertEquals("Size of a newly created SealableSet should be 0", 0, set.size());
    }

    @Test
    public void testSealableSetAllowsAddAndContains() {
        Resolver resolver = getResolver();
        ImmutableSetFactory factory = new ImmutableSetFactory();

        @SuppressWarnings("unchecked")
        SealableSet<String> set = (SealableSet<String>) factory.newInstance(Object.class, null, resolver);

        assertTrue("Adding a new element should return true", set.add("test"));
        assertTrue("Set should contain the added element", set.contains("test"));
        assertEquals("Set size should be 1 after adding one element", 1, set.size());
    }

    @Test
    public void testSealableSetUsesResolverSuppliedSealedSupplier() throws Exception {
        Resolver resolver = getResolver();
        ImmutableSetFactory factory = new ImmutableSetFactory();

        @SuppressWarnings("unchecked")
        SealableSet<Object> set = (SealableSet<Object>) factory.newInstance(Object.class, null, resolver);

        // Use reflection to obtain the private sealedSupplier field from SealableSet.
        Field supplierField = SealableSet.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object setSupplier = supplierField.get(set);
        Object resolverSupplier = resolver.getSealedSupplier();

        assertSame("SealableSet should have been constructed with the Resolver's sealed supplier",
                resolverSupplier, setSupplier);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsException() {
        ImmutableSetFactory factory = new ImmutableSetFactory();

        // Passing a null resolver should result in a NullPointerException because the factory
        // dereferences resolver.getSealedSupplier().
        factory.newInstance(Object.class, null, null);
    }
}
