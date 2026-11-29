package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit test for {@link MapResolver#traverseCollection(JsonObject)}.
 *
 * The test creates a concrete {@link TestMapResolver} that supplies the minimal
 * infrastructure required by {@link MapResolver} (constructor arguments and
 * abstract method implementations) but otherwise delegates to the real
 * {@code MapResolver} logic.  This allows us to verify the collection‑traversal
 * behaviour in isolation.
 */
public class MapResolver_traverseCollection_4_SBTest {

    /**
     * Minimal stub for {@link ReferenceTracker}.  All methods are no‑ops or
     * return {@code null/false} because reference handling is not exercised
     * by this test.
     */
    private static class StubReferenceTracker implements ReferenceTracker {
        @Override public Long getReference(Object obj) { return null; }
        @Override public void addReference(Object obj, Long id) { }
        @Override public Object getReference(Long id) { return null; }
        @Override public boolean isReference(Object obj) { return false; }
        @Override public boolean isReferenceable(Object obj) { return false; }
        @Override public void clear() { }
    }

    /**
     * Minimal stub for {@link Converter}.  The {@code convert} method simply
     * returns the supplied value unchanged.
     */
    private static class StubConverter implements Converter {
        @Override public Object convert(Object value, Class<?> targetClass) { return value; }
        @Override public Object convert(Object value, java.lang.reflect.Type targetType) { return value; }
        @Override public Object convert(Object value, java.lang.reflect.Type targetType, java.lang.reflect.Type genericType) { return value; }
    }

    /**
     * Concrete subclass of {@link MapResolver} that supplies the required
     * constructor arguments and implements the abstract helper methods with
     * no‑op behaviour.  The methods are declared {@code public} because the
     * corresponding methods in {@link Resolver} are {@code public}.
     */
    private static class TestMapResolver extends MapResolver {

        private final ReadOptions readOptions;
        private final StubReferenceTracker referenceTracker;
        private final StubConverter converter;

        TestMapResolver() {
            this.readOptions = new ReadOptions();               // default options – all classes are referenceable
            this.referenceTracker = new StubReferenceTracker();
            this.converter = new StubConverter();
            // invoke the protected constructor of Resolver via super
            super(readOptions, referenceTracker, converter);
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            // Not needed for this test – the target collection is already supplied.
            return null;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // No‑op – reference‑graph handling is not part of this unit test.
        }

        @Override
        public ReferenceTracker getReferences() {
            return referenceTracker;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public Injector getInjector() {
            // Not required for collection traversal.
            return null;
        }
    }

    @Test
    public void testTraverseCollection() {
        // Build a JsonObject that represents a collection containing a mixture of values.
        JsonObject json = new JsonObject();
        Object[] items = new Object[] { "string", null, 42L, true, 3.14 };
        json.setItems(items);

        // Use a mutable collection as the target that will be populated by traverseCollection().
        List<Object> target = new ArrayList<>();
        json.setTarget(target);

        // Verify the JsonObject starts in the unfinished state.
        assertFalse("JsonObject should start unfinished", json.isFinished);

        // Execute the method under test.
        TestMapResolver resolver = new TestMapResolver();
        resolver.traverseCollection(json);

        // The target collection must now contain exactly the same elements in the same order.
        assertEquals("Target collection size should match items length", items.length, target.size());
        for (int i = 0; i < items.length; i++) {
            assertEquals("Element at index " + i + " should match", items[i], target.get(i));
        }

        // After processing, the JsonObject must be marked as finished.
        assertTrue("JsonObject should be marked finished after traversal", json.isFinished);
    }
}
