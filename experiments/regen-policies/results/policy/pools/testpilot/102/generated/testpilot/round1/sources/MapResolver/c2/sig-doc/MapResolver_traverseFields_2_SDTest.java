package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_traverseFields_2_SDTest {

    @Test
    public void testTraverseFields() throws Exception {
        // ----- Build the object that will be referenced (has an @id) -----
        JsonObject target = new JsonObject();
        target.put("@id", "1");
        target.put("value", "hello");

        // ----- Build the object that contains a reference to the above object (has an @ref) -----
        JsonObject refMap = new JsonObject();
        refMap.put("@ref", "1");               // this is the placeholder that should be replaced
        JsonObject source = new JsonObject();
        source.put("refField", refMap);        // field that should be resolved to 'target'

        // ----- Prepare a MapResolver and inject the id‑map it needs for resolution -----
        MapResolver resolver = new MapResolver();               // default ctor (exists in json‑io)
        // The resolver keeps a private Map<String, JsonObject> called 'idMap'.
        // Populate it via reflection.
        Field idMapField = MapResolver.class.getDeclaredField("idMap");
        idMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, JsonObject> idMap = (Map<String, JsonObject>) idMapField.get(resolver);
        if (idMap == null) {
            idMap = new HashMap<>();
        }
        idMap.put("1", target);
        idMapField.set(resolver, idMap);

        // ----- Invoke the method under test -----
        resolver.traverseFields(source);

        // ----- Verify that the reference has been replaced with the actual object -----
        Object resolved = source.get("refField");
        assertSame("The @ref placeholder should be replaced with the target JsonObject instance",
                target, resolved);

        // The resolved map must no longer contain the @ref entry.
        assertFalse("Resolved object must not contain '@ref' after traversal",
                ((JsonObject) resolved).containsKey("@ref"));
        // The original @id must still be present on the target.
        assertEquals("hello", ((JsonObject) resolved).get("value"));
    }
}
