package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.tracker.ReferenceTracker;
import com.cedarsoftware.io.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_traverseFields_2_SDTest {

    @Test
    public void testTraverseFields() throws Exception {
        // ----- arrange -------------------------------------------------------
        // The object that will be referenced via @ref
        Map<String, Object> target = new HashMap<>();
        target.put("value", "hello");

        // Create the resolver that will perform the substitution.
        // MapResolver requires three collaborators; we can supply default instances.
        ReadOptions readOptions = new ReadOptions();          // default read options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // default tracker
        Converter converter = new Converter();                // default converter

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Inject the target object into the resolver's private id‑map (id -> object)
        Field idMapField = MapResolver.class.getDeclaredField("idMap");
        idMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> idMap = (Map<Integer, Object>) idMapField.get(resolver);
        idMap.put(42, target);               // simulate an earlier @id:42 object

        // Build a JsonObject that contains a field referencing the above id
        JsonObject childRef = new JsonObject();
        childRef.put("@ref", 42);             // the reference we want to resolve

        JsonObject root = new JsonObject();
        root.put("child", childRef);          // field that should be replaced
        root.put("name", "root");             // a normal field that must stay unchanged

        // ----- act -----------------------------------------------------------
        resolver.traverseFields(root);

        // ----- assert --------------------------------------------------------
        // The @ref entry should now be the exact same instance we placed in the id‑map
        Object replaced = root.get("child");
        assertSame("The @ref should be replaced with the target object from idMap", target, replaced);

        // Verify that non‑reference fields are untouched
        assertEquals("root", root.get("name"));
    }
}
