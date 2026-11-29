package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_traverseFields_2_SDTest {

    @Test
    public void testTraverseFields() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a JsonObject that represents an object with an @id
        // ------------------------------------------------------------
        JsonObject idObject = new JsonObject();
        idObject.put("@id", "1");
        idObject.put("value", "the real object");

        // ------------------------------------------------------------
        // 2. Build a JsonObject that references the above object via @ref
        // ------------------------------------------------------------
        JsonObject refHolder = new JsonObject();
        JsonObject refObject = new JsonObject();
        refObject.put("@ref", "1");
        refHolder.put("child", refObject);   // the field that will be traversed

        // ------------------------------------------------------------
        // 3. Prepare a MapResolver and inject the id‑to‑object map entry
        // ------------------------------------------------------------
        // MapResolver now requires explicit construction arguments.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // The internal map is private; use reflection to seed it.
        Field idMapField = MapResolver.class.getDeclaredField("idMap");
        idMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> idMap = (Map<String, Object>) idMapField.get(resolver);
        idMap.put("1", idObject);

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        resolver.traverseFields(refHolder);

        // ------------------------------------------------------------
        // 5. Verify that the @ref entry has been replaced with the real object
        // ------------------------------------------------------------
        Object after = refHolder.get("child");
        assertSame("The @ref entry should be replaced by the actual object from the id map",
                idObject, after);

        // Ensure that other fields (if any) are untouched – here we only have one.
        assertEquals("The map should still contain exactly one entry", 1, refHolder.size());
    }

    // -----------------------------------------------------------------
    // Minimal stub for JsonObject – the real JsonObject in json‑io extends
    // LinkedHashMap<String,Object>.  This stub provides the same behaviour
    // needed for the test without pulling in the external library.
    // -----------------------------------------------------------------
    @SuppressWarnings("serial")
    private static class JsonObject extends java.util.LinkedHashMap<String, Object> {
        // No additional behaviour required for this test.
    }
}
