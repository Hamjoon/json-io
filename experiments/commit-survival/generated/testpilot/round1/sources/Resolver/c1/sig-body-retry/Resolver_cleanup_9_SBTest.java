package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code cleanup()} method of {@link Resolver}.
 * The test creates a concrete subclass that exposes the method and the
 * internal state, populates the state, invokes {@code cleanup()}, and then
 * verifies that the state has been cleared and that {@code sealedSupplier.seal()}
 * was called exactly once.
 */
public class Resolver_cleanup_9_SBTest {

    /** Concrete subclass that makes the protected members visible for testing. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
            super(readOptions, referenceTracker, converter);
        }

        /** Minimal implementation of the abstract method – not used in this test. */
        @Override
        protected void assignField(JsonObject jsonObject, Injector injector, Object target) {
            // no‑op for test purposes
        }

        /** Expose the protected cleanup method. */
        public void callCleanup() {
            super.cleanup();
        }
    }

    /** Helper to set a private field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to get a private field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testCleanup() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create resolver with mocked constructor arguments
        // -----------------------------------------------------------------
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        TestResolver resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // Populate the internal collections/fields via reflection
        // 1. references (ReferenceTracker)
        setField(resolver, "references", mockReferenceTracker);

        // 2. unresolvedRefs (Collection<UnresolvedReference>)
        Collection<?> unresolvedRefs = new ArrayList<>();
        unresolvedRefs.add(Mockito.mock(UnresolvedReference.class));
        setField(resolver, "unresolvedRefs", unresolvedRefs);

        // 3. prettyMaps (Collection<Missingfields>)
        Collection<?> prettyMaps = new ArrayList<>();
        prettyMaps.add(Mockito.mock(Missingfields.class));
        setField(resolver, "prettyMaps", prettyMaps);

        // 4. missingFields (Collection<Missingfields>)
        Collection<?> missingFields = new ArrayList<>();
        missingFields.add(Mockito.mock(Missingfields.class));
        setField(resolver, "missingFields", missingFields);

        // 5. stack (Deque<JsonObject>)
        Deque<JsonObject> stack = new ArrayDeque<>();
        stack.add(Mockito.mock(JsonObject.class));
        setField(resolver, "stack", stack);

        // 6. visited (Set<JsonObject>)
        Set<JsonObject> visited = new HashSet<>();
        visited.add(Mockito.mock(JsonObject.class));
        setField(resolver, "visited", visited);

        // 7. readOptions (ReadOptions) – already set via constructor, but we replace it
        setField(resolver, "readOptions", mockReadOptions);

        // 8. sealedSupplier (SealedSupplier) – mock to verify seal()
        SealedSupplier mockSupplier = Mockito.mock(SealedSupplier.class);
        setField(resolver, "sealedSupplier", mockSupplier);

        // -----------------------------------------------------------------
        // Act – invoke the protected cleanup logic
        // -----------------------------------------------------------------
        resolver.callCleanup();

        // -----------------------------------------------------------------
        // Assert – collections should be cleared
        // -----------------------------------------------------------------
        assertTrue("unresolvedRefs should be empty",
                ((Collection<?>) getField(resolver, "unresolvedRefs")).isEmpty());

        assertTrue("prettyMaps should be empty",
                ((Collection<?>) getField(resolver, "prettyMaps")).isEmpty());

        assertTrue("missingFields should be empty",
                ((Collection<?>) getField(resolver, "missingFields")).isEmpty());

        assertTrue("stack should be empty",
                ((Deque<?>) getField(resolver, "stack")).isEmpty());

        assertTrue("visited should be empty",
                ((Set<?>) getField(resolver, "visited")).isEmpty());

        // -----------------------------------------------------------------
        // Assert – reference fields should be nulled
        // -----------------------------------------------------------------
        assertNull("references should be null after cleanup",
                getField(resolver, "references"));

        assertNull("readOptions should be null after cleanup",
                getField(resolver, "readOptions"));

        assertNull("sealedSupplier should be null after cleanup",
                getField(resolver, "sealedSupplier"));

        // -----------------------------------------------------------------
        // Verify that seal() was called exactly once on the mocked supplier
        // -----------------------------------------------------------------
        Mockito.verify(mockSupplier, Mockito.times(1)).seal();
    }
}
