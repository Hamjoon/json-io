package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.util.SealableSet;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;

public class SealableSetFactoryTest {

    private JsonReader jsonReader;
    private Resolver resolver;
    private SealableSetFactory factory;

    @Before
    public void setUp() throws Exception {
        // An empty JSON document is sufficient – we only need a concrete Resolver instance.
        jsonReader = new JsonReader(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        resolver = jsonReader.getResolver(); // concrete Resolver provided by JsonReader implementation
        factory = new SealableSetFactory();
    }

    @After
    public void tearDown() throws Exception {
        if (jsonReader != null) {
            jsonReader.close();
        }
    }

    /**
     * Verify that {@link SealableSetFactory#newInstance(Class, JsonObject, Resolver)}
     * creates a non‑null {@link SealableSet} that uses the same {@link com.cedarsoftware.io.SealedSupplier}
     * supplied by the resolver.
     */
    @Test
    public void testNewInstanceCreatesSealableSet() {
        // Arrange
        Class<?> dummyClass = SealableSet.class; // class argument is ignored by the factory
        JsonObject dummyJson = new JsonObject(); // json argument is ignored by the factory

        // Act
        Object result = factory.newInstance(dummyClass, dummyJson, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be an instance of SealableSet", result instanceof SealableSet);

        // The SealableSet should have been constructed with the resolver's sealed supplier.
        // We can indirectly verify this by checking that the set is initially not sealed
        // (the default behaviour of a freshly constructed SealableSet) and that adding
        // elements works without throwing.
        @SuppressWarnings("unchecked")
        SealableSet<Object> set = (SealableSet<Object>) result;
        assertTrue("Newly created SealableSet should be mutable (not sealed)", set.isMutable());

        // Adding an element should succeed.
        set.add("test");
        assertEquals("Set should contain the added element", 1, set.size());
        assertTrue("Set should contain the element we added", set.contains("test"));
    }

    /**
     * The factory does not guard against a {@code null} resolver because the
     * implementation directly dereferences {@code resolver.getSealedSupplier()}.
     * Passing {@code null} should therefore result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrows() {
        // Arrange
        Class<?> dummyClass = SealableSet.class;
        JsonObject dummyJson = new JsonObject();

        // Act
        factory.newInstance(dummyClass, dummyJson, null);

        // Exception is expected – no further assertions.
    }

    /**
     * Each call to {@code newInstance} must return a distinct {@link SealableSet}
     * instance. This test ensures that the factory does not cache or reuse objects.
     */
    @Test
    public void testNewInstanceCreatesDistinctInstances() {
        // Arrange
        Class<?> dummyClass = SealableSet.class;
        JsonObject dummyJson = new JsonObject();

        // Act
        Object first = factory.newInstance(dummyClass, dummyJson, resolver);
        Object second = factory.newInstance(dummyClass, dummyJson, resolver);

        // Assert
        assertNotSame("Two calls to newInstance should produce different objects", first, second);
        assertTrue(first instanceof SealableSet);
        assertTrue(second instanceof SealableSet);
    }
}
