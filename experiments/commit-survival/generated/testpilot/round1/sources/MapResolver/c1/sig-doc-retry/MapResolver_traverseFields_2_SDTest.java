package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class MapResolver_traverseFields_2_SDTest {

    @Test
    public void testTraverseFields() {
        // Create a resolver that will hold the @id → object mappings.
        MapResolver resolver = new MapResolver(new ReadOptions(),
                                               new ReferenceTracker(),
                                               new Converter());

        // -----------------------------------------------------------------
        // 1) Build the target object that carries an @id.
        // -----------------------------------------------------------------
        JsonObject target = new JsonObject();
        target.put("@id", "obj1");
        target.put("name", "targetObject");
        target.put("value", 42);

        // Register the target object – this should store it in the resolver's
        // internal id‑map but leave the object unchanged.
        resolver.traverseFields(target);

        // -----------------------------------------------------------------
        // 2) Build an object that contains a reference to the target via @ref.
        // -----------------------------------------------------------------
        JsonObject refHolder = new JsonObject();
        JsonObject refMap = new JsonObject();
        refMap.put("@ref", "obj1");               // reference to the target
        refHolder.put("child", refMap);           // field that should be replaced

        // Before traversal the field holds the reference map.
        assertTrue(refHolder.get("child") instanceof JsonObject);
        assertEquals("obj1", ((JsonObject) refHolder.get("child")).get("@ref"));

        // -----------------------------------------------------------------
        // 3) Invoke traverseFields on the holder. The resolver must replace
        //    the @ref map with the actual target object instance.
        // -----------------------------------------------------------------
        resolver.traverseFields(refHolder);

        // After traversal the "child" entry should be the exact same instance
        // that was registered earlier (the target object).
        Object resolved = refHolder.get("child");
        assertSame("The @ref should be resolved to the original target object",
                target, resolved);

        // The resolved object must still contain its original data.
        assertEquals("targetObject", ((JsonObject) resolved).get("name"));
        assertEquals(42, ((JsonObject) resolved).get("value"));
    }
}
