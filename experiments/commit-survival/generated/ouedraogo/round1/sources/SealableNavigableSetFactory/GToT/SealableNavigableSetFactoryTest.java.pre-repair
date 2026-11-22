package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link SealableNavigableSetFactory}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal usage – a {@link SealableNavigableSet} is created and is of the expected type.</li>
 *   <li>Behaviour when {@code null} arguments are supplied (edge‑case / exception testing).</li>
 *   <li>Verification that the supplied {@link Resolver} is actually used (the same {@code SealedSupplier}
 *       instance returned by {@code resolver.getSealedSupplier()} is passed to the {@code SealableNavigableSet}
 *       constructor).</li>
 * </ul>
 *
 * <p>Only the public API shown in the problem statement is used – no mocking or subclassing of library
 * abstract classes/interfaces is performed.
 */
public class SealableNavigableSetFactoryTest {

    private SealableNavigableSetFactory factory;
    private Resolver resolver;                // concrete resolver provided by JsonReader
    private JsonObject dummyJsonObject;       // can be empty – the factory does not inspect it

    @Before
    public void setUp() throws Exception {
        factory = new SealableNavigableSetFactory();

        // JsonReader creates a concrete Resolver implementation internally.
        // An empty JSON object ("{}") is sufficient – we only need the resolver instance.
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes()),
                new ReadOptions()
        );
        resolver = reader.getResolver();

        dummyJsonObject = new JsonObject();   // empty map‑like object
    }

    /**
     * Basic happy‑path test: the factory must return a {@link SealableNavigableSet}
     * that is constructed with the {@code SealedSupplier} supplied by the resolver.
     */
    @Test
    public void testNewInstanceCreatesSealableNavigableSet() {
        Object result = factory.newInstance(
                java.util.NavigableSet.class,
                dummyJsonObject,
                resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be an instance of SealableNavigableSet",
                result instanceof SealableNavigableSet);

        // Verify that the set is functional (add / contains) – this also proves that the
        // internal sealed‑supplier is not immediately sealing the collection.
        @SuppressWarnings("unchecked")
        SealableNavigableSet<String> set = (SealableNavigableSet<String>) result;
        assertTrue("Set should be empty initially", set.isEmpty());

        set.add("alpha");
        assertEquals("Set size after one add", 1, set.size());
        assertTrue("Set must contain the added element", set.contains("alpha"));
    }

    /**
     * The factory does not guard against a {@code null} resolver.
     * Expect a {@link NullPointerException} when {@code resolver} is null.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        factory.newInstance(
                java.util.NavigableSet.class,
                dummyJsonObject,
                null);   // resolver is null → NPE inside factory
    }

    /**
     * Passing {@code null} for the {@code Class<?>} argument must not affect creation.
     * The factory ignores the class parameter and still returns a valid set.
     */
    @Test
    public void testNewInstanceWithNullClassReturnsSet() {
        Object result = factory.newInstance(
                null,               // class is null
                dummyJsonObject,
                resolver);

        assertNotNull("Factory should still create a set when class argument is null", result);
        assertTrue("Result must still be a SealableNavigableSet", result instanceof SealableNavigableSet);
    }

    /**
     * Passing {@code null} for the {@code JsonObject} argument must not affect creation.
     * The factory does not read the JsonObject, so a valid set should still be produced.
     */
    @Test
    public void testNewInstanceWithNullJsonObjectReturnsSet() {
        Object result = factory.newInstance(
                java.util.NavigableSet.class,
                null,               // JsonObject is null
                resolver);

        assertNotNull("Factory should still create a set when JsonObject argument is null", result);
        assertTrue("Result must still be a SealableNavigableSet", result instanceof SealableNavigableSet);
    }

    /**
     * Verify that the {@code SealedSupplier} used by the created set is the exact
     * instance returned by the resolver.  This is done via reflection on the
     * private field {@code sealedSupplier} of {@link SealableNavigableSet}.
     *
     * <p>Reflection is acceptable here because the test only inspects
     * internal state for verification – it does not modify library code.
     */
    @Test
    public void testSealedSupplierIsSameAsResolverSupplier() throws Exception {
        Object result = factory.newInstance(
                java.util.NavigableSet.class,
                dummyJsonObject,
                resolver);

        assertTrue(result instanceof SealableNavigableSet);
        SealableNavigableSet<?> set = (SealableNavigableSet<?>) result;

        // Use reflection to obtain the private field holding the supplier
        java.lang.reflect.Field supplierField = SealableNavigableSet.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object supplierFromSet = supplierField.get(set);

        assertSame("The SealedSupplier used by the set must be the resolver's supplier",
                resolver.getSealedSupplier(),
                supplierFromSet);
    }
}
