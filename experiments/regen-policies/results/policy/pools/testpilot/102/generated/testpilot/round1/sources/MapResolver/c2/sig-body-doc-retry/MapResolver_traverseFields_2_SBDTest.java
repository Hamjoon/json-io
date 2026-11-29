package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Fixed version of {@code MapResolver_traverseFields_2_SBDTest}.
 * <p>
 * The original test failed to compile because the library classes
 * {@code Converter}, {@code ReadOptions}, {@code ReferenceTracker} and
 * {@code MapResolver} were not imported and the subclass did not match the
 * visibility and constructor signature of {@code MapResolver}.  The fixes are:
 * <ul>
 *   <li>Import the missing classes.</li>
 *   <li>Provide a constructor that forwards arguments to {@code super(...)}.</li>
 *   <li>Make the overridden accessor methods {@code public} to match the
 *       superclass visibility.</li>
 *   <li>Keep the original test logic unchanged.</li>
 * </ul>
 */
public class MapResolver_traverseFields_2_SBDTest {

    /**
     * Minimal stub of the library's JsonObject used only for this test.
     */
    @SuppressWarnings("unchecked")
    static class JsonObject extends HashMap<Object, Object> {
        private Object target;
        private Long referenceId;
        private Object value;
        private Object[] items;

        Object getTarget() {
            return target;
        }

        void setTarget(Object target) {
            this.target = target;
        }

        Long getReferenceId() {
            return referenceId;
        }

        void setReferenceId(Long referenceId) {
            this.referenceId = referenceId;
        }

        Object getValue() {
            return value;
        }

        void setValue(Object value) {
            this.value = value;
        }

        void setItems(Object[] items) {
            this.items = items;
        }

        Object[] getItems() {
            return items;
        }
    }

    /**
     * Test subclass of {@link MapResolver} that injects mocked collaborators
     * and records calls to {@code push(JsonObject)}.
     */
    static class TestMapResolver extends MapResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;
        final List<JsonObject> pushed = new ArrayList<>();

        TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);               // forward to the real constructor
            this.readOptions = ro;
            this.referenceTracker = rt;
            this.converter = cv;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public ReferenceTracker getReferences() {
            return referenceTracker;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }

        @Override
        protected void push(JsonObject obj) {
            // Record the pushed object for verification.
            pushed.add(obj);
        }
    }

    @Test
    public void testTraverseFields() {
        // ----- Mocks ---------------------------------------------------------
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        // No injector map needed for this test.
        Mockito.when(mockReadOptions.getDeepInjectorMap(Mockito.any())).thenReturn(null);
        // No non‑referenceable class handling needed.
        Mockito.when(mockReadOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);

        Converter mockConverter = Mockito.mock(Converter.class);
        // No conversion support in this test.
        Mockito.when(mockConverter.isConversionSupportedFor(Mockito.any(), Mockito.any())).thenReturn(false);

        ReferenceTracker mockRefTracker = Mockito.mock(ReferenceTracker.class);
        JsonObject referencedObject = new JsonObject();
        referencedObject.put("id", "refTarget");
        Mockito.when(mockRefTracker.getOrThrow(42L)).thenReturn(referencedObject);

        // ----- Build the JsonObject to be traversed -------------------------
        JsonObject root = new JsonObject();
        // null field
        root.put("nullField", null);
        // array field
        String[] array = new String[]{"alpha", "beta"};
        root.put("arrayField", array);
        // reference field
        JsonObject refRhs = new JsonObject();
        refRhs.setReferenceId(42L);
        root.put("refField", refRhs);
        // set a non‑null target so that getReadOptions().getDeepInjectorMap(...) is invoked
        root.setTarget(new Object());

        // ----- Resolve --------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver(mockReadOptions, mockRefTracker, mockConverter);
        resolver.traverseFields(root);

        // ----- Assertions -----------------------------------------------------
        // null field should stay null
        assertThat(root.get("nullField"), is(nullValue()));

        // array field should be unchanged (the same instance)
        assertThat(root.get("arrayField"), sameInstance(array));

        // reference field should be replaced with the object returned by ReferenceTracker
        assertThat(root.get("refField"), sameInstance(referencedObject));

        // a JsonObject representing the array should have been pushed
        assertThat(resolver.pushed, hasSize(1));
        JsonObject pushedArrayObj = resolver.pushed.get(0);
        assertThat(pushedArrayObj.getItems(), arrayContaining("alpha", "beta"));
    }
}
