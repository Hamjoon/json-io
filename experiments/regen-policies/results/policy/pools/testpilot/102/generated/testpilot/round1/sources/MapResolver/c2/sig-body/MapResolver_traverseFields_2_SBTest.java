package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link MapResolver#traverseFields(JsonObject)}.
 */
public class MapResolver_traverseFields_2_SBTest {

    /**
     * Verifies that {@code traverseFields} correctly:
     * <ul>
     *   <li>leaves {@code null} values unchanged,</li>
     *   <li>pushes nested {@link JsonObject}s that are not reference objects,</li>
     *   <li>replaces a {@link JsonObject} that carries a reference id with the actual referenced object,</li>
     *   <li>clears the target after processing.</li>
     * </ul>
     */
    @Test
    public void testTraverseFields() throws Exception {
        // ----- Mocks for the MapResolver collaborators -----
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        // No injector map for any class
        Mockito.when(readOptions.getDeepInjectorMap(Mockito.any())).thenReturn(null);
        // No non‑referenceable class handling needed for this test
        Mockito.when(readOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);

        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class); // not used in this test

        // ----- Test double for MapResolver that records pushes -----
        class TestMapResolver extends MapResolver {
            final List<JsonObject> pushed = new ArrayList<>();

            TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
                // The superclass likely has a no‑arg constructor; we just keep the fields for our overrides.
                super();
                this.readOptions = ro;
                this.referenceTracker = rt;
                this.converter = cv;
            }

            // Fields that the real MapResolver would obtain via protected getters.
            private final ReadOptions readOptions;
            private final ReferenceTracker referenceTracker;
            private final Converter converter;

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
            protected void push(JsonObject obj) {
                pushed.add(obj);
            }
        }

        TestMapResolver resolver = new TestMapResolver(readOptions, referenceTracker, converter);

        // ----- Build the JsonObject structure to be traversed -----
        JsonObject root = new JsonObject();

        // 1. A null entry – should stay null.
        root.put("nullField", null);

        // 2. A plain nested JsonObject – should be pushed.
        JsonObject nested = new JsonObject();
        nested.put("innerKey", "innerValue");
        root.put("nestedField", nested);

        // 3. A JsonObject that represents a reference (has a reference id).
        JsonObject refHolder = new JsonObject();
        // Set the reference id to 1L – use reflection in case the setter is not public.
        try {
            // Prefer a public setter if it exists.
            java.lang.reflect.Method setter = JsonObject.class.getMethod("setReferenceId", Long.class);
            setter.invoke(refHolder, 1L);
        } catch (NoSuchMethodException ignored) {
            // Fall back to direct field access.
            java.lang.reflect.Field field = JsonObject.class.getDeclaredField("referenceId");
            field.setAccessible(true);
            field.set(refHolder, 1L);
        }
        root.put("refField", refHolder);

        // The object that the reference id should resolve to.
        JsonObject actualReference = new JsonObject();
        actualReference.put("realKey", "realValue");

        // Mock the ReferenceTracker to return the actual object for id 1L.
        Mockito.when(referenceTracker.getOrThrow(1L)).thenReturn(actualReference);

        // ----- Execute the method under test -----
        resolver.traverseFields(root);

        // ----- Assertions -----
        // 1. The target of the root JsonObject must be cleared.
        assertNull("Root JsonObject target should be cleared after traversal", root.getTarget());

        // 2. Null entry stays null.
        assertTrue("nullField should still be present", root.containsKey("nullField"));
        assertNull("nullField value must be null", root.get("nullField"));

        // 3. Nested JsonObject is unchanged but was pushed.
        assertSame("nestedField should still reference the original nested JsonObject",
                nested, root.get("nestedField"));
        assertThat("nested JsonObject should have been pushed", resolver.pushed,
                Matchers.hasItem(nested));

        // 4. Reference holder is replaced by the actual referenced object and not pushed.
        assertSame("refField should be replaced by the resolved reference object",
                actualReference, root.get("refField"));
        assertThat("Reference holder must NOT be pushed", resolver.pushed,
                Matchers.not(Matchers.hasItem(refHolder)));
    }
}
