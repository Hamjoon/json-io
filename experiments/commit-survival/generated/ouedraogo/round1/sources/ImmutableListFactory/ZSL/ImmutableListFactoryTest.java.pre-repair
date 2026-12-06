package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ImmutableListFactory}.
 *
 * The tests cover the following scenarios:
 * <ul>
 *   <li>Successful creation of a {@link SealableList} instance.</li>
 *   <li>The {@link SealableList} returned contains the {@link SealedSupplier}
 *       supplied by the {@link Resolver}.</li>
 *   <li>Behaviour when a {@code null} {@link Resolver} is supplied (expect
 *       {@link NullPointerException}).</li>
 * </ul>
 *
 * Because the library does not expose a public API to retrieve the
 * {@code SealedSupplier} from a {@code SealableList}, the test uses
 * reflection to verify that the internal field (named {@code sealedSupplier})
 * holds the exact object returned by the {@link Resolver}.
 *
 * The test also verifies that the list is initially empty and that it
 * behaves like a normal mutable {@link List}.
 */
public class ImmutableListFactoryTest {

    /**
     * Minimal concrete implementation of {@link Resolver} that only
     * provides a {@link SealedSupplier}. All other abstract methods are
     * implemented as no‑ops because they are not exercised by the
     * {@code ImmutableListFactory}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        TestResolver(SealedSupplier supplier) {
            // The super‑constructor requires three arguments; the concrete
            // classes used here have public no‑arg constructors.
            super(new ReadOptions(), new ReferenceTracker(), null);
            this.supplier = supplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return supplier;
        }

        // -----------------------------------------------------------------
        // The following methods are not used by ImmutableListFactory.
        // They are implemented with empty bodies or trivial returns to
        // satisfy the abstract contract.
        // -----------------------------------------------------------------
        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }
    }

    /**
     * Simple {@link SealedSupplier} implementation used for verification.
     * The real library supplies a richer implementation, but for the
     * purpose of this test an empty concrete class is sufficient.
     */
    private static class DummySealedSupplier implements SealedSupplier {
        // No behaviour required for the current tests.
    }

    /**
     * Helper method that extracts the private {@code sealedSupplier}
     * field from a {@link SealableList} using reflection.
     *
     * @param list the SealableList instance
     * @return the {@link SealedSupplier} stored inside the list
     * @throws Exception if reflection fails
     */
    private static SealedSupplier extractSealedSupplier(SealableList<?> list) throws Exception {
        Field field = SealableList.class.getDeclaredField("sealedSupplier");
        field.setAccessible(true);
        return (SealedSupplier) field.get(list);
    }

    @Test
    public void testNewInstanceCreatesSealableList() throws Exception {
        // Arrange: create a resolver that returns a known DummySealedSupplier
        DummySealedSupplier expectedSupplier = new DummySealedSupplier();
        Resolver resolver = new TestResolver(expectedSupplier);
        ImmutableListFactory factory = new ImmutableListFactory();

        // Act: invoke the factory method
        Object result = factory.newInstance(List.class, new JsonObject(), resolver);

        // Assert: the result must be a SealableList
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a SealableList", result instanceof SealableList);

        SealableList<?> sealableList = (SealableList<?>) result;

        // The new list should be empty
        assertTrue("New SealableList should be empty", sealableList.isEmpty());

        // The internal sealedSupplier must be the one supplied by the resolver
        SealedSupplier actualSupplier = extractSealedSupplier(sealableList);
        assertSame("SealedSupplier inside SealableList differs from resolver's supplier",
                expectedSupplier, actualSupplier);
    }

    @Test
    public void testNewInstanceReturnsMutableListBeforeSealing() {
        // Arrange
        Resolver resolver = new TestResolver(new DummySealedSupplier());
        ImmutableListFactory factory = new ImmutableListFactory();

        // Act
        @SuppressWarnings("unchecked")
        SealableList<String> list = (SealableList<String>) factory.newInstance(List.class,
                new JsonObject(),
                resolver);

        // Verify that normal List operations work (add, get, size)
        list.add("first");
        list.add("second");

        assertEquals("List size after adds", 2, list.size());
        assertEquals("First element", "first", list.get(0));
        assertEquals("Second element", "second", list.get(1));
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        // Arrange
        ImmutableListFactory factory = new ImmutableListFactory();

        // Act – this should throw NullPointerException because the factory
        // unconditionally calls resolver.getSealedSupplier()
        factory.newInstance(List.class, new JsonObject(), null);
    }
}
