package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

/**
 * Tests for {@link ObjectResolver#traverseCollection(JsonObject)}.
 */
public class ObjectResolver_traverseCollection_4_SBDTest {

    /**
     * Verify that {@code traverseCollection} correctly processes a mixture of
     * inline values and a reference to an already‑resolved object.
     */
    @Test
    public void testTraverseCollection() throws Exception {
        // ----- 1. Prepare the target collection (a List) -----------------
        List<Object> targetList = new ArrayList<>();

        // ----- 2. Build the JsonObject that represents the collection -----
        JsonObject collectionJson = new JsonObject();
        collectionJson.setTarget(targetList);                     // the collection to fill
        // The JSON array contains: a plain String and a reference JsonObject
        JsonObject refJson = new JsonObject();
        Long refId = 42L;
        // set the reference id on the JsonObject that will act as a reference
        setReferenceId(refJson, refId);
        // The inline value
        String inlineValue = "inline-string";
        collectionJson.setJsonArray(new Object[]{inlineValue, refJson});

        // ----- 3. Build the referenced JsonObject (already resolved) -----
        JsonObject resolvedJson = new JsonObject();
        String resolvedValue = "resolved-object";
        resolvedJson.setTarget(resolvedValue);
        // The resolver will look up this object via its reference id
        setReferenceId(resolvedJson, refId);

        // ----- 4. Create a test‑specific ObjectResolver ----------------
        // Mock collaborators required by ObjectResolver's constructor
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(readOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);
        ReferenceTracker referenceTracker = new ReferenceTracker(); // real tracker
        Converter converter = Mockito.mock(Converter.class);

        TestResolver resolver = new TestResolver(readOptions, referenceTracker, converter);
        // Populate the resolver's reference tracker with the pre‑resolved object
        resolver.getReferenceTracker().put(refId, resolvedJson);

        // ----- 5. Invoke the protected method via the public wrapper -----
        resolver.publicTraverseCollection(collectionJson);

        // ----- 6. Verify the collection contents ------------------------
        assertEquals(2, targetList.size());
        assertEquals(inlineValue, targetList.get(0));
        assertEquals(resolvedValue, targetList.get(1));

        // ----- 7. Verify that the JsonObject was cleared ----------------
        assertNull("jsonArray should be cleared after traversal",
                collectionJson.getJsonArray());

        // ----- 8. Verify that no unresolved references were recorded -------
        List<?> unresolved = (List<?>) getField(resolver, "unresolvedRefs");
        assertTrue("There should be no unresolved references", unresolved.isEmpty());
    }

    /* --------------------------------------------------------------------
     * Helper: set the private reference‑id field on a JsonObject.
     * -------------------------------------------------------------------- */
    private static void setReferenceId(JsonObject obj, Long id) throws Exception {
        Field f = JsonObject.class.getDeclaredField("referenceId");
        f.setAccessible(true);
        f.set(obj, id);
    }

    /* --------------------------------------------------------------------
     * Helper: read a private field from an object via reflection.
     * -------------------------------------------------------------------- */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /* --------------------------------------------------------------------
     * Test‑specific subclass that makes the protected method public and
     * supplies minimal stub implementations for the other methods used by
     * {@code traverseCollection}.
     * -------------------------------------------------------------------- */
    private static class TestResolver extends ObjectResolver {

        private final ReferenceTracker referenceTracker;

        public TestResolver(ReadOptions readOptions,
                            ReferenceTracker referenceTracker,
                            Converter converter) {
            super(readOptions, referenceTracker, converter);
            this.referenceTracker = referenceTracker;
        }

        /** expose the reference tracker so the test can pre‑populate it */
        public ReferenceTracker getReferenceTracker() {
            return referenceTracker;
        }

        /** expose the protected method so the test can call it */
        public void publicTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        // ----- Stub implementations required by traverseCollection -----
        @Override
        protected Object readWithFactoryIfExists(Object element, Injector injector) {
            // No factories are used in this test
            return null;
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // No actual instantiation needed for the simple test data
            return null;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // No stack handling needed for this test
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            // No special type handling required for the test data
        }

        @Override
        protected ReadOptions getReadOptions() {
            // The mock supplied via the constructor already returns the
            // desired behaviour, but we keep the method for completeness.
            return super.getReadOptions();
        }
    }
}
