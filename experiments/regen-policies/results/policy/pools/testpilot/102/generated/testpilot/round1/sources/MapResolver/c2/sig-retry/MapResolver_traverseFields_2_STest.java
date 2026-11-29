package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

import org.mockito.Mockito;

/**
 * Tests for {@link MapResolver#traverseFields(JsonObject)}.
 */
public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() {
        // -----------------------------------------------------------------
        // Arrange – create the collaborators required by MapResolver
        // -----------------------------------------------------------------
        // The three constructor arguments expected by MapResolver.
        ReadOptions   options   = Mockito.mock(ReadOptions.class);
        ReferenceTracker tracker = Mockito.mock(ReferenceTracker.class);
        Converter     converter = Mockito.mock(Converter.class);

        // The MapResolver under test.  It creates its own internal map that we
        // can retrieve via the public getMap() accessor after traversal.
        MapResolver resolver = new MapResolver(options, tracker, converter);

        // Build a JsonObject that contains a predictable set of fields.
        // JsonObject has a public constructor that accepts a Map of fields.
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("alpha", "A");
        fields.put("beta", 123);
        fields.put("gamma", true);
        JsonObject jsonObj = new JsonObject(fields);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // -----------------------------------------------------------------
        // Assert – the internal map of the resolver now contains the same
        // entries that were supplied by the JsonObject.
        // -----------------------------------------------------------------
        Map<String, Object> target = resolver.getMap();   // public accessor

        assertEquals("Map should contain the same number of entries as the JsonObject fields",
                     fields.size(), target.size());

        for (Map.Entry<String, Object> entry : fields.entrySet()) {
            assertTrue("Map should contain key: " + entry.getKey(), target.containsKey(entry.getKey()));
            assertEquals("Value for key '" + entry.getKey() + "' should match",
                         entry.getValue(), target.get(entry.getKey()));
        }
    }
}
