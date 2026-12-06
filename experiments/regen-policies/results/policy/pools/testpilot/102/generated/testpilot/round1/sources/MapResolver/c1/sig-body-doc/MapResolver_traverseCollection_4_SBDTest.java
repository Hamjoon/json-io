package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapResolver_traverseCollection_4_SBDTest {

    /**
     * Minimal concrete MapResolver that provides just enough implementation for the
     * protected {@code traverseCollection} method to run without touching the rest of
     * the library.  All other abstract/complex behaviours are stubbed out.
     */
    private static class TestMapResolver extends MapResolver {
        // No‑arg constructor required by the superclass.
        public TestMapResolver() {
            super(null, null, null, null);
        }

        // createInstance is used by traverseCollection to obtain a fresh collection.
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            List<Object> list = new ArrayList<>();
            jsonObj.setTarget(list);
            return list;
        }

        // push is used for nested objects – not needed for this test.
        @Override
        protected void push(JsonObject jsonObj) {
            // no‑op
        }

        // The following methods are never exercised by the simple test case,
        // but they must exist because the abstract base class requires them.
        @Override
        protected References getReferences() {
            return null; // not used in this test
        }

        @Override
        protected ReadOptions getReadOptions() {
            return null; // not used in this test
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op – not needed for primitive values
        }

        @Override
        protected Injector getInjector() {
            return null; // not used
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // Arrange – a JsonObject that represents a collection with simple inline values.
        JsonObject jsonObj = new JsonObject();
        Object[] items = new Object[] { "alpha", 123L, Boolean.TRUE, 4.56 };
        jsonObj.setItems(items);
        // No target collection yet – traverseCollection must create one.
        jsonObj.setTarget(null);
        // Ensure the "finished" flag is false initially.
        // (If the field is package‑private we can set it via reflection.)
        java.lang.reflect.Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonObj, false);

        // Act – invoke the protected method via a concrete subclass.
        TestMapResolver resolver = new TestMapResolver();
        java.lang.reflect.Method method = MapResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        method.setAccessible(true);
        method.invoke(resolver, jsonObj);

        // Assert – the JsonObject should now be marked finished.
        assertTrue("JsonObject should be marked finished", jsonObj.isFinished());

        // The target should be a collection containing the same elements in order.
        @SuppressWarnings("unchecked")
        Collection<Object> result = (Collection<Object>) jsonObj.getTarget();
        assertNotNull("Target collection should have been created", result);
        assertThat("Result collection size", result, hasSize(items.length));
        // Verify order for List implementations.
        if (result instanceof List) {
            List<Object> list = (List<Object>) result;
            assertEquals("First element", "alpha", list.get(0));
            assertEquals("Second element", 123L, list.get(1));
            assertEquals("Third element", Boolean.TRUE, list.get(2));
            assertEquals("Fourth element", 4.56, list.get(3));
        } else {
            // For generic collections just check that all items are present.
            for (Object item : items) {
                assertThat("Result should contain " + item, result, hasItem(item));
            }
        }
    }
}
