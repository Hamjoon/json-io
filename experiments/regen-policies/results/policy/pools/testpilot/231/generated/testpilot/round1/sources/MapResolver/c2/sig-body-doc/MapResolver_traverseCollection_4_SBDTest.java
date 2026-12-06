package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Unit test for {@link MapResolver#traverseCollection(JsonObject)}.
 * <p>
 * The test creates a concrete {@link MapResolver} subclass that supplies the
 * abstract/protected collaborators required by {@code traverseCollection}.
 * A {@link JsonObject} is prepared with a mixture of primitive values,
 * {@code null}s and an empty target collection. After invoking the method
 * the target collection must contain the same elements in the same order and
 * the {@code JsonObject} must be marked as finished.
 */
public class MapResolver_traverseCollection_4_SBDTest {

    /** Helper to set a (possibly private) field via reflection. */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Minimal concrete MapResolver that stubs out the infrastructure needed for the test. */
    private static class TestMapResolver extends MapResolver {
        // No‑op for push – the test does not need a stack.
        @Override
        protected void push(JsonObject jsonObj) { /* nothing */ }

        // createInstance is used to create the collection when the target is null.
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // For the purpose of this test we only need to handle collection creation.
            // If the JsonObject already has a target, just return it.
            if (jsonObj.getTarget() != null) {
                return jsonObj.getTarget();
            }
            // Default to an ArrayList.
            List<Object> list = new ArrayList<>();
            jsonObj.setTarget(list);
            return list;
        }

        // The test never resolves references, so a dummy implementation is sufficient.
        @Override
        protected References getReferences() {
            return new References() {
                @Override public JsonObject getOrThrow(Long id) { throw new IllegalStateException("No refs"); }
                @Override public void add(Long id, JsonObject obj) {}
                @Override public boolean contains(Long id) { return false; }
            };
        }

        // The test never checks read‑options, so return a stub that treats everything as referenceable.
        @Override
        protected ReadOptions getReadOptions() {
            return new ReadOptions() {
                @Override public boolean isNonReferenceableClass(Class<?> cls) { return false; }
            };
        }

        // Expose the protected method for the test.
        public void invokeTraverse(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- arrange ---------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver();

        JsonObject json = new JsonObject();

        // Prepare a mixture of values: String, Long, Boolean, and null.
        Object[] items = new Object[] { "alpha", 42L, Boolean.TRUE, null };
        // Use reflection to set the private fields of JsonObject (items, target, isFinished).
        setField(json, "items", items);
        setField(json, "target", new ArrayList<>());   // empty collection to be filled
        setField(json, "isFinished", false);          // start as not finished

        // ----- act -------------------------------------------------------------
        resolver.invokeTraverse(json);

        // ----- assert -----------------------------------------------------------
        // The JsonObject must now be marked as finished.
        Field finishedField = json.getClass().getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        assertTrue("JsonObject should be marked finished", (Boolean) finishedField.get(json));

        // The target collection must contain the same elements in order.
        @SuppressWarnings("unchecked")
        Collection<Object> result = (Collection<Object>) json.getTarget();
        assertThat(result, instanceOf(List.class));
        List<Object> list = (List<Object>) result;

        assertThat(list, hasSize(4));
        assertThat(list.get(0), equalTo("alpha"));
        assertThat(list.get(1), equalTo(42L));
        assertThat(list.get(2), equalTo(Boolean.TRUE));
        assertThat(list.get(3), nullValue());
    }
}
