package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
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
        TestResolver resolver = new TestResolver();
        // Populate the resolver's reference map with the pre‑resolved object
        resolver.getReferences().put(refId, resolvedJson);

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
     * supplies minimal stub implementations for the other protected methods
     * used by {@code traverseCollection}.
     * -------------------------------------------------------------------- */
    private static class TestResolver extends ObjectResolver {

        // expose the reference map used by the base class
        @Override
        public Map<Long, JsonObject> getReferences() {
            // the base class already has a field called 'references';
            // we simply return it (it is initialised in the super‑constructor)
            return super.getReferences();
        }

        // make the protected method callable from the test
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
        protected void createInstance(JsonObject jsonObj) {
            // No actual instantiation needed for the simple test data
        }

        @Override
        protected void push(JsonObject jsonObj) {
            // No stack handling needed for this test
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // No special type handling required for the test data
        }

        @Override
        protected ReadOptions getReadOptions() {
            // Return a mock that treats every class as referenceable
            ReadOptions mock = Mockito.mock(ReadOptions.class);
            Mockito.when(mock.isNonReferenceableClass(Mockito.any())).thenReturn(false);
            return mock;
        }
    }
}
