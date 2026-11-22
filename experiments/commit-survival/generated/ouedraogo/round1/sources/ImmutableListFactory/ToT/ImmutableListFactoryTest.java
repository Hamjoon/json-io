package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableList;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link ImmutableListFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal creation of a {@link SealableList} via {@code newInstance}</li>
 *   <li>Behaviour when {@code null} arguments are supplied</li>
 *   <li>Default implementations of {@link JsonReader.ClassFactory#isObjectFinal()} and
 *       {@link JsonReader.ClassFactory#gatherRemainingValues(Resolver, JsonObject, java.util.List, java.util.Set)}</li>
 * </ul>
 */
public class ImmutableListFactoryTest {

    /** A minimal concrete {@link Resolver} implementation that can be instantiated in tests.
     *  All abstract methods are given dummy implementations because they are not exercised
     *  by {@link ImmutableListFactory}. */
    private static class TestResolver extends Resolver {
        private final SealedSupplier sealedSupplier;

        TestResolver(SealedSupplier sealedSupplier) {
            // The super‑constructor requires three arguments.  All three have public no‑arg
            // constructors in the library, so we can safely create them here.
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
            this.sealedSupplier = sealedSupplier;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op – not needed for these tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return sealedSupplier;
        }
    }

    /** Helper that creates a ready‑to‑use {@link ImmutableListFactory} instance. */
    private ImmutableListFactory factory() {
        return new ImmutableListFactory();
    }

    /** Helper that creates a {@link TestResolver} with a freshly allocated {@link SealedSupplier}. */
    private TestResolver resolverWithNewSupplier() {
        return new TestResolver(new SealedSupplier());
    }

    @Test
    public void testNewInstanceCreatesSealableList() {
        // Arrange
        ImmutableListFactory factory = factory();
        TestResolver resolver = resolverWithNewSupplier();
        JsonObject dummyJsonObject = new JsonObject(); // content irrelevant for this factory

        // Act
        Object result = factory.newInstance(List.class, dummyJsonObject, resolver);

        // Assert
        assertNotNull("Factory should never return null", result);
        assertThat("Result must be a SealableList", result, instanceOf(SealableList.class));

        @SuppressWarnings("unchecked")
        SealableList<Object> list = (SealableList<Object>) result;

        // The list must be empty immediately after creation.
        assertTrue("Newly created list should be empty", list.isEmpty());

        // The list must have been constructed with the exact SealedSupplier supplied by the resolver.
        // SealableList stores the supplier internally; we can verify that the list becomes sealed
        // when the supplier is triggered.
        // The SealedSupplier's contract is that calling get() returns a Boolean indicating
        // whether the list is sealed.  Since we cannot access the internal field directly,
        // we use the public API: adding an element, then sealing, then ensuring further adds
        // throw IllegalStateException.
        list.add("first");
        // Seal the list via the supplier – the supplier's get() method seals the list.
        resolver.getSealedSupplier().get();   // triggers sealing
        try {
            list.add("second");
            fail("Adding to a sealed list should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path
        }
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrows() {
        // Arrange
        ImmutableListFactory factory = factory();
        JsonObject dummyJsonObject = new JsonObject();

        // Act – this should throw NPE because the implementation dereferences resolver
        factory.newInstance(Object.class, dummyJsonObject, null);
    }

    @Test
    public void testIsObjectFinalUsesDefaultImplementation() {
        // The default implementation of isObjectFinal() in the interface returns false.
        ImmutableListFactory factory = factory();
        assertFalse("Default isObjectFinal should be false", factory.isObjectFinal());
    }

    @Test
    public void testGatherRemainingValuesDoesNothingByDefault() {
        // The default implementation is a no‑op; we simply verify that it does not throw.
        ImmutableListFactory factory = factory();
        TestResolver resolver = resolverWithNewSupplier();
        JsonObject dummyJsonObject = new JsonObject();

        // Prepare dummy arguments – they are not inspected by the default method.
        java.util.List<Object> arguments = new java.util.ArrayList<>();
        java.util.Set<String> excluded = new java.util.HashSet<>();

        // No exception should be thrown.
        factory.gatherRemainingValues(resolver, dummyJsonObject, arguments, excluded);
    }

    @Test
    public void testNewInstanceIgnoresProvidedClassParameter() {
        // The factory does not use the supplied Class<?> argument; any class should be accepted.
        ImmutableListFactory factory = factory();
        TestResolver resolver = resolverWithNewSupplier();
        JsonObject dummyJsonObject = new JsonObject();

        Object result1 = factory.newInstance(String.class, dummyJsonObject, resolver);
        Object result2 = factory.newInstance(Integer.class, dummyJsonObject, resolver);

        assertThat(result1, instanceOf(SealableList.class));
        assertThat(result2, instanceOf(SealableList.class));
        // The two results must be distinct objects.
        assertNotSame("Each invocation should produce a new instance", result1, result2);
    }
}
