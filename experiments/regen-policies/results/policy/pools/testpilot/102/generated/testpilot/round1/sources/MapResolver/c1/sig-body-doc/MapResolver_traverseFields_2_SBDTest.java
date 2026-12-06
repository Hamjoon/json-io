package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link MapResolver#traverseFields(JsonObject)}.
 */
public class MapResolver_traverseFields_2_SBDTest {

    /**
     * Verifies that a {@code JsonObject} containing a reference id is replaced with the
     * actual referenced {@code JsonObject} obtained from the {@link ReferenceTracker}.
     */
    @Test
    public void testTraverseFields() {
        // ----- Mocks for the collaborators used by MapResolver -----
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        // The injector map is not needed for this test, so return null.
        Mockito.when(mockReadOptions.getDeepInjectorMap(Mockito.any())).thenReturn(null);
        // No class is considered non‑referenceable for this test.
        Mockito.when(mockReadOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);

        ReferenceTracker mockRefTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // ----- Prepare the referenced JsonObject (the object that should replace the @ref) -----
        JsonObject actualReferencedObject = new JsonObject();
        actualReferencedObject.put("realField", "realValue");

        // The JsonObject that carries the @ref (i.e. has a reference id)
        JsonObject refHolder = new JsonObject();
        refHolder.setReferenceId(42L);               // simulate {"@ref":42}
        // The ReferenceTracker must return the real object when asked for id 42.
        Mockito.when(mockRefTracker.getOrThrow(42L)).thenReturn(actualReferencedObject);

        // ----- Prepare the main JsonObject that will be traversed -----
        JsonObject root = new JsonObject();
        root.put("someField", "simpleValue");        // a normal field – should stay untouched
        root.put("refField", refHolder);             // the field that contains a @ref

        // ----- Create a concrete MapResolver that uses the mocks -----
        TestMapResolver resolver = new TestMapResolver(mockReadOptions, mockRefTracker, mockConverter);

        // ----- Execute the method under test -----
        resolver.traverseFields(root);

        // ----- Assertions -------------------------------------------------------
        // The normal field must be unchanged.
        assertThat(root.get("someField"), is("simpleValue"));

        // The field that originally held a @ref must now hold the actual referenced object.
        Object after = root.get("refField");
        assertThat(after, sameInstance(actualReferencedObject));

        // After traversal the target of the root JsonObject must be cleared (set to null).
        assertNull(root.getTarget());

        // Verify that the ReferenceTracker was consulted exactly once with the correct id.
        Mockito.verify(mockRefTracker, Mockito.times(1)).getOrThrow(42L);
    }

    /**
     * Minimal concrete subclass of {@link MapResolver} that injects mocked collaborators.
     * The {@code push} method is overridden to be a no‑op because the test does not need
     * stack handling.
     */
    private static class TestMapResolver extends MapResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;

        TestMapResolver(ReadOptions readOptions,
                        ReferenceTracker referenceTracker,
                        Converter converter) {
            this.readOptions = readOptions;
            this.referenceTracker = referenceTracker;
            this.converter = converter;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        protected ReferenceTracker getReferences() {
            return referenceTracker;
        }

        @Override
        protected Converter getConverter() {
            return converter;
        }

        @Override
        protected void push(JsonObject jsonObject) {
            // No‑op for this test – we only care about reference substitution.
        }

        // The original MapResolver implementation expects a protected method
        // `getDeepInjectorMap(Class<?>)` on ReadOptions; we already stubbed it to return null.
    }
}
