package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;

public class ImmutableListFactoryTest {

    /**
     * Helper that creates a {@link Resolver} by constructing a {@link JsonReader}
     * with an empty JSON document. The {@link JsonReader} supplies a concrete
     * implementation of {@link Resolver} that can be used in the tests.
     */
    private static Resolver createResolver() {
        // An empty JSON object "{}" is sufficient – we never actually read it.
        ByteArrayInputStream emptyJson = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(emptyJson, new ReadOptions());
        return reader.getResolver();
    }

    /**
     * Verify that {@code ImmutableListFactory.newInstance} returns a non‑null
     * {@link SealableList} backed by the same {@link com.cedarsoftware.io.SealedSupplier}
     * that the {@link Resolver} supplies.
     */
    @Test
    public void testNewInstanceReturnsSealableListWithCorrectSupplier() throws Exception {
        Resolver resolver = createResolver();
        ImmutableListFactory factory = new ImmutableListFactory();

        Object result = factory.newInstance(List.class, null, resolver);
        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be a SealableList", result instanceof SealableList);

        SealableList<?> sealableList = (SealableList<?>) result;

        // The SealableList holds a reference to the sealed supplier passed in its constructor.
        // Use reflection to obtain the private field named "sealer" (the actual name in the
        // library is "sealedSupplier", but we guard against either name).
        java.lang.reflect.Field supplierField = null;
        for (String possibleName : new String[]{"sealedSupplier", "sealer", "sealingSupplier"}) {
            try {
                supplierField = SealableList.class.getDeclaredField(possibleName);
                break;
            } catch (NoSuchFieldException ignored) {
            }
        }
        assertNotNull("Unable to locate the sealed supplier field inside SealableList", supplierField);
        supplierField.setAccessible(true);
        Object listSupplier = supplierField.get(sealableList);
        Object resolverSupplier = resolver.getSealedSupplier();

        assertSame("SealableList must use the resolver's sealed supplier",
                resolverSupplier, listSupplier);
    }

    /**
     * The list created by the factory must be empty initially and behave like a normal mutable list
     * until it is sealed. This test adds a few elements, checks size, then verifies that the list
     * can be sealed via the supplier and becomes immutable afterwards.
     */
    @Test
    public void testSealableListIsInitiallyMutableAndEmpty() throws Exception {
        Resolver resolver = createResolver();
        ImmutableListFactory factory = new ImmutableListFactory();

        @SuppressWarnings("unchecked")
        SealableList<String> list = (SealableList<String>) factory.newInstance(List.class, null, resolver);
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Mutate the list before it is sealed.
        list.add("alpha");
        list.add("beta");
        assertEquals("List should contain two elements after additions", 2, list.size());
        assertEquals("First element must be 'alpha'", "alpha", list.get(0));
        assertEquals("Second element must be 'beta'", "beta", list.get(1));

        // Seal the list using the supplier obtained from the resolver.
        // The exact API of SealedSupplier is not public; however, the supplier is a
        // functional interface that, when invoked, returns a sealed version of the list.
        // We invoke it via reflection to avoid depending on its concrete type.
        java.lang.reflect.Method getMethod = resolver.getSealedSupplier().getClass().getMethod("get");
        @SuppressWarnings("unchecked")
        List<String> sealed = (List<String>) getMethod.invoke(resolver.getSealedSupplier());

        // The sealed list should be equal to the original list's contents but immutable.
        assertEquals("Sealed list must have same size as original", list.size(), sealed.size());
        assertTrue("Sealed list must contain the same elements", sealed.containsAll(list));

        // Attempting to modify the sealed list should throw an UnsupportedOperationException.
        try {
            sealed.add("gamma");
            fail("Sealed list should not allow modification");
        } catch (UnsupportedOperationException expected) {
            // Expected path
        }
    }

    /**
     * Multiple calls to {@code newInstance} must produce distinct {@link SealableList}
     * objects (no shared internal state).
     */
    @Test
    public void testFactoryCreatesDistinctInstances() {
        Resolver resolver = createResolver();
        ImmutableListFactory factory = new ImmutableListFactory();

        Object first = factory.newInstance(List.class, null, resolver);
        Object second = factory.newInstance(List.class, null, resolver);

        assertNotSame("Each call must produce a new instance", first, second);
        assertTrue(first instanceof SealableList);
        assertTrue(second instanceof SealableList);
    }

    /**
     * Passing a non‑null {@link JsonObject} should not affect the created list.
     * This test supplies a minimal JsonObject and verifies that the result is still
     * a proper SealableList.
     */
    @Test
    public void testNewInstanceIgnoresJsonObjectParameter() {
        Resolver resolver = createResolver();
        ImmutableListFactory factory = new ImmutableListFactory();

        JsonObject dummy = new JsonObject();
        dummy.put("ignored", "value");

        Object result = factory.newInstance(List.class, dummy, resolver);
        assertTrue("Result must still be a SealableList when JsonObject is supplied",
                result instanceof SealableList);
    }

    /**
     * Verify that a {@code null} resolver leads to a {@link NullPointerException}
     * because the factory unconditionally dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsException() {
        ImmutableListFactory factory = new ImmutableListFactory();
        factory.newInstance(List.class, null, null);
    }

    /**
     * Ensure that the factory reports the default behavior for the optional
     * methods defined in {@link com.cedarsoftware.io.JsonReader.ClassFactory}.
     * The default implementations should return {@code false} for {@code isObjectFinal}
     * and do nothing for {@code gatherRemainingValues}.
     */
    @Test
    public void testDefaultClassFactoryMethods() {
        ImmutableListFactory factory = new ImmutableListFactory();

        // The default method isObjectFinal() returns false.
        assertFalse("Default isObjectFinal should be false", factory.isObjectFinal());

        // gatherRemainingValues should not throw and should leave arguments unchanged.
        java.util.List<Object> arguments = new java.util.ArrayList<>();
        java.util.Set<String> excluded = new java.util.HashSet<>();
        // We use a dummy resolver (same as before) – the method does nothing.
        factory.gatherRemainingValues(createResolver(), new JsonObject(), arguments, excluded);
        assertTrue("Arguments list must remain empty after gatherRemainingValues", arguments.isEmpty());
        assertTrue("Excluded set must remain empty after gatherRemainingValues", excluded.isEmpty());
    }
}
