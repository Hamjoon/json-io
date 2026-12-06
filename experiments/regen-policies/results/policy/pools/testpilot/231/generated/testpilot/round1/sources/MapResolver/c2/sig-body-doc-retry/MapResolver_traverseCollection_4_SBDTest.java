package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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

    /** Minimal stub implementation of {@link ReadOptions}. */
    private static class StubReadOptions implements ReadOptions {
        @Override public boolean isNonReferenceableClass(Class<?> cls) { return false; }
        @Override public boolean isCustomOption(String name) { return false; }
        @Override public Object getCustomOption(String name) { return null; }
        @Override public boolean isReadOnly() { return false; }
        @Override public boolean isReadOnly(Class<?> cls) { return false; }
        @Override public boolean isReadOnly(Field field) { return false; }
        @Override public boolean isReadOnly(Method method) { return false; }
        @Override public boolean isReadOnly(Object obj) { return false; }
        // any future methods added to the interface will have default implementations
        // (Java 8+ allows default methods, otherwise the compiler will flag them)
    }

    /** Minimal stub implementation of {@link ReferenceTracker}. */
    private static class StubReferenceTracker implements ReferenceTracker {
        @Override public JsonObject getOrThrow(Long id) { throw new IllegalStateException("No refs"); }
        @Override public void add(Long id, JsonObject obj) { /* no‑op */ }
        @Override public boolean contains(Long id) { return false; }
    }

    /** Minimal concrete {@link MapResolver} that only needs to expose {@code traverseCollection}. */
    private static class TestMapResolver extends MapResolver {
        public TestMapResolver() {
            super(new StubReadOptions(), new StubReferenceTracker(), null);
        }

        // The original method in Resolver is public; we keep the same visibility.
        @Override
        public void push(JsonObject jsonObj) {
            // No‑op – the test does not need a stack.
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
