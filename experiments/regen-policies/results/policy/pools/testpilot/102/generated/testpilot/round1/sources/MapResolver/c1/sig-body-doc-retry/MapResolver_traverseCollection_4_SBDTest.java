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

    /**
     * Minimal concrete {@link MapResolver} that supplies just enough behaviour for the
     * protected {@code traverseCollection} method to be exercised.  All other abstract
     * members are stubbed out.
     */
    private static class TestMapResolver extends MapResolver {

        /** Constructor matching the current {@link MapResolver} signature. */
        public TestMapResolver() {
            // The real MapResolver expects a ReadOptions, a ReferenceTracker and a Converter.
            // For this isolated test we can safely pass {@code null} for each.
            super(null, null, null);
        }

        /** {@inheritDoc} – create a simple {@link ArrayList} to hold the collection items. */
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            List<Object> list = new ArrayList<>();
            jsonObj.setTarget(list);
            return list;
        }

        /** {@inheritDoc} – not required for this test. */
        @Override
        public void push(JsonObject jsonObj) {
            // no‑op
        }

        /** {@inheritDoc} – not required for this test. */
        @Override
        public ReferenceTracker getReferences() {
            return null; // not used
        }

        /** {@inheritDoc} – not required for this test. */
        @Override
        public ReadOptions getReadOptions() {
            return null; // not used
        }

        /** {@inheritDoc} – not required for this test. */
        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op – primitive values are handled directly by the base class
        }

        /** {@inheritDoc} – not required for this test. */
        @Override
        public Injector getInjector() {
            return null; // not used
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- arrange ---------------------------------------------------------
        JsonObject jsonObj = new JsonObject();
        Object[] items = new Object[] { "alpha", 123L, Boolean.TRUE, 4.56 };
        jsonObj.setItems(items);
        jsonObj.setTarget(null);                     // no collection yet

        // ensure the "finished" flag starts as false (field is package‑private)
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonObj, false);

        // ----- act -------------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver();
        Method traverse = MapResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, jsonObj);

        // ----- assert ----------------------------------------------------------
        assertTrue("JsonObject should be marked finished", jsonObj.isFinished());

        @SuppressWarnings("unchecked")
        Collection<Object> result = (Collection<Object>) jsonObj.getTarget();
        assertNotNull("Target collection should have been created", result);
        assertThat("Result collection size", result, hasSize(items.length));

        // Verify order when the concrete collection is a List
        if (result instanceof List) {
            List<Object> list = (List<Object>) result;
            assertEquals("First element", "alpha", list.get(0));
            assertEquals("Second element", 123L, list.get(1));
            assertEquals("Third element", Boolean.TRUE, list.get(2));
            assertEquals("Fourth element", 4.56, list.get(3));
        } else {
            // otherwise just check that every expected item is present
            for (Object item : items) {
                assertThat("Result should contain " + item, result, hasItem(item));
            }
        }
    }
}
