package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link MapResolver#traverseCollection(com.cedarsoftware.util.io.JsonObject)}.
 * <p>
 * The original test failed because the library version used in the kata does not contain
 * {@code com.cedarsoftware.util.io.JsonObject} nor a {@code JsonReader} constructor
 * for {@code MapResolver}.  In the current version {@code MapResolver} expects a
 * {@code ReadOptions} instance and the {@code JsonObject} type is simply a
 * {@code java.util.HashMap<String,Object>}.  To keep the test self‑contained we
 * provide a minimal stub {@code JsonObject} that extends {@code HashMap}.
 */
public class MapResolver_traverseCollection_4_STest {

    /** Minimal stub that mimics the library's JsonObject (a Map). */
    private static class JsonObject extends HashMap<String, Object> {
        private static final long serialVersionUID = 1L;
    }

    /**
     * Sub‑class that exposes the protected {@code traverseCollection} method as a public one
     * so the test can invoke it directly.
     */
    private static class TestableMapResolver extends MapResolver {
        TestableMapResolver(ReadOptions readOptions, Map<Integer, Object> references, ClassLoader classLoader) {
            super(readOptions, references, classLoader);
        }

        public void callTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() {
        // ----- arrange --------------------------------------------------------
        // Mock ReadOptions – every element that the resolver tries to read will be
        // resolved to the constant string "RESOLVED".
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(mockReadOptions.readObject(Mockito.any()))
               .thenReturn("RESOLVED");

        // Minimal constructor arguments required by MapResolver.
        Map<Integer, Object> references = new HashMap<>();
        ClassLoader cl = null; // default class loader is fine for this test.

        TestableMapResolver resolver = new TestableMapResolver(mockReadOptions, references, cl);

        // The collection that will receive the resolved values.
        List<Object> targetCollection = new ArrayList<>();

        // Build a JsonObject that mimics the structure expected by traverseCollection:
        //   - a "target" entry holding the collection to fill.
        //   - a "values" entry holding the raw JSON values (as a List).
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("target", targetCollection);

        List<Object> rawValues = new ArrayList<>();
        rawValues.add("raw‑value‑1");
        rawValues.add("raw‑value‑2");
        jsonObj.put("values", rawValues);

        // ----- act ------------------------------------------------------------
        resolver.callTraverseCollection(jsonObj);

        // ----- assert ---------------------------------------------------------
        // The target collection should now contain two resolved entries.
        assertEquals("Target collection should contain two elements after traversal",
                     2, targetCollection.size());

        // Every element must be the value returned by the mocked ReadOptions.
        for (Object element : targetCollection) {
            assertEquals("Each element must be the resolved placeholder", "RESOLVED", element);
        }

        // Verify that the ReadOptions was invoked exactly once per raw value.
        Mockito.verify(mockReadOptions, Mockito.times(2)).readObject(Mockito.any());
    }
}
