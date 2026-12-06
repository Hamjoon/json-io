package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.util.Set;

import static org.junit.Assert.*;

public class ImmutableSetFactoryTest {

    /**
     * Helper method that creates a real Resolver instance by using JsonReader.
     * The resolver is fully initialised (it supplies a proper SealedSupplier).
     */
    private Resolver createRealResolver() {
        // JsonReader has a constructor that accepts an InputStream and ReadOptions.
        // An empty stream is sufficient because we never read from it in this test.
        JsonReader reader = new JsonReader(new ByteArrayInputStream(new byte[0]), new com.cedarsoftware.io.ReadOptions());
        return reader.getResolver();
    }

    /**
     * Verify that {@code ImmutableSetFactory.newInstance(...)} returns a non‑null,
     * empty {@link SealableSet} when supplied with a valid resolver.
     */
    @Test
    public void testNewInstanceCreatesEmptySealableSet() {
        ImmutableSetFactory factory = new ImmutableSetFactory();
        Resolver resolver = createRealResolver();

        // The class and JsonObject arguments are not used by the implementation,
        // but we pass non‑null values to prove they are ignored.
        Class<?> dummyClass = Object.class;
        JsonObject dummyJson = new JsonObject();

        Object result = factory.newInstance(dummyClass, dummyJson, resolver);

        // The result must be a SealableSet instance.
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableSet", result instanceof SealableSet);

        // SealableSet implements Set, so we can safely cast and inspect its contents.
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;
        assertTrue("Newly created set should be empty", set.isEmpty());
        assertEquals("Size of newly created set should be 0", 0, set.size());
    }

    /**
     * The factory does not use the {@code Class<?>} argument.
     * Passing {@code null} should still produce a valid SealableSet.
     */
    @Test
    public void testNewInstanceWithNullClass() {
        ImmutableSetFactory factory = new ImmutableSetFactory();
        Resolver resolver = createRealResolver();

        JsonObject dummyJson = new JsonObject();

        Object result = factory.newInstance(null, dummyJson, resolver);
        assertNotNull("Result must not be null when class argument is null", result);
        assertTrue("Result must still be a SealableSet", result instanceof SealableSet);
    }

    /**
     * The factory does not use the {@code JsonObject} argument.
     * Passing {@code null} should still produce a valid SealableSet.
     */
    @Test
    public void testNewInstanceWithNullJsonObject() {
        ImmutableSetFactory factory = new ImmutableSetFactory();
        Resolver resolver = createRealResolver();

        Object result = factory.newInstance(Object.class, null, resolver);
        assertNotNull("Result must not be null when JsonObject argument is null", result);
        assertTrue("Result must still be a SealableSet", result instanceof SealableSet);
    }

    /**
     * Passing a {@code null} resolver is illegal because the implementation
     * dereferences it to obtain a {@code SealedSupplier}.  The expected
     * behaviour is a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsException() {
        ImmutableSetFactory factory = new ImmutableSetFactory();

        // Both class and JsonObject are irrelevant for this test.
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    /**
     * Verify that the factory method really returns a *new* instance on each call.
     * Two consecutive calls must not return the same object reference.
     */
    @Test
    public void testNewInstanceReturnsDistinctInstances() {
        ImmutableSetFactory factory = new ImmutableSetFactory();
        Resolver resolver = createRealResolver();

        Object first = factory.newInstance(Object.class, new JsonObject(), resolver);
        Object second = factory.newInstance(Object.class, new JsonObject(), resolver);

        assertNotSame("Two calls to newInstance should produce distinct objects", first, second);
    }
}
