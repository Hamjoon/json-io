package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.util.io.JsonObject;
import com.cedarsoftware.util.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_traverseCollection_4_STest {

    /**
     * Sub‑class that exposes the protected {@code traverseCollection} method as a public one
     * so the test can invoke it directly.
     */
    private static class TestableMapResolver extends MapResolver {
        TestableMapResolver(JsonReader jsonReader, Map<Integer, Object> references, ClassLoader classLoader) {
            super(jsonReader, references, classLoader);
        }

        public void callTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() {
        // ----- arrange --------------------------------------------------------
        // Mock JsonReader – every element that the resolver tries to read will be
        // resolved to the constant string "RESOLVED".
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Mockito.when(mockReader.readObject(Mockito.any()))
               .thenReturn("RESOLVED");

        // Minimal constructor arguments required by MapResolver.
        Map<Integer, Object> references = new HashMap<>();
        ClassLoader cl = null; // default class loader is fine for this test.

        TestableMapResolver resolver = new TestableMapResolver(mockReader, references, cl);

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

        // Every element must be the value returned by the mocked JsonReader.
        for (Object element : targetCollection) {
            assertEquals("Each element must be the resolved placeholder", "RESOLVED", element);
        }

        // Verify that the JsonReader was invoked exactly once per raw value.
        Mockito.verify(mockReader, Mockito.times(2)).readObject(Mockito.any());
    }
}
