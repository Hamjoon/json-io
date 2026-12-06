package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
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
        refMap.put("@ref", "1");               // placeholder that should be replaced
        JsonObject source = new JsonObject();
        source.put("refField", refMap);        // field that should be resolved to 'target'

        // ----- Prepare the dependencies required by MapResolver -----
        ReadOptions readOptions = new ReadOptions();          // default options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // tracks object references
        Converter converter = new Converter(readOptions, referenceTracker); // performs conversion

        // ----- Create a MapResolver with the required constructor -----
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // ----- Inject the id‑map that the resolver uses for resolution -----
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
        assertSame(
                "The @ref placeholder should be replaced with the target JsonObject instance",
                target,
                resolved
        );

        // The resolved map must no longer contain the @ref entry.
        assertFalse(
                "Resolved object must not contain '@ref' after traversal",
                ((JsonObject) resolved).containsKey("@ref")
        );

        // The original @id must still be present on the target.
        assertEquals("hello", ((JsonObject) resolved).get("value"));
    }
}
