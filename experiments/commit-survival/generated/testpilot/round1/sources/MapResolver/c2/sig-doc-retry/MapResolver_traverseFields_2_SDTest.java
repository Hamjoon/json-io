package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Unit test for {@link MapResolver#traverseFields(com.cedarsoftware.io.JsonObject)}.
 *
 * The test builds a small JSON‑IO object graph that uses the {@code @id}/{@code @ref}
 * mechanism and verifies that {@code traverseFields} replaces the {@code @ref}
 * placeholder with the actual map instance that carries the matching {@code @id}.
 */
public class MapResolver_traverseFields_2_SDTest {

    @Test
    public void testTraverseFields() {
        // ------------------------------------------------------------
        // 1. Build a JSON‑IO structure that contains an @id object and a
        //    separate @ref placeholder that should resolve to the @id object.
        // ------------------------------------------------------------
        JsonObject root = new JsonObject();
        root.put("@id", "0");                     // root object id (not used by the test)
        root.put("name", "root");

        // The object that will be referenced later.
        JsonObject child = new JsonObject();
        child.put("@id", "1");
        child.put("value", "child");
        root.put("child", child);

        // A separate map that only contains a @ref to the child object.
        JsonObject refPlaceholder = new JsonObject();
        refPlaceholder.put("@ref", "1");
        root.put("refChild", refPlaceholder);

        // ------------------------------------------------------------
        // 2. Run the resolver.
        // ------------------------------------------------------------
        // MapResolver requires three collaborators: ReadOptions, ReferenceTracker and Converter.
        // The default constructors give us a clean, empty configuration suitable for the test.
        ReadOptions options = new ReadOptions();
        ReferenceTracker tracker = new ReferenceTracker();
        Converter converter = new Converter();

        MapResolver resolver = new MapResolver(options, tracker, converter);
        resolver.traverseFields(root);

        // ------------------------------------------------------------
        // 3. Verify that the @ref entry has been replaced with the actual
        //    child map instance and that the placeholder no longer contains
        //    the @ref key.
        // ------------------------------------------------------------
        Object resolved = root.get("refChild");
        assertTrue("The resolved object should be a Map", resolved instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> resolvedMap = (Map<String, Object>) resolved;

        // The resolved map must be the exact same instance that was stored under "child".
        assertSame("The @ref should resolve to the original @id map instance", child, resolvedMap);

        // The @ref key must have been removed after resolution.
        assertFalse("The resolved map must no longer contain the @ref key",
                resolvedMap.containsKey("@ref"));

        // The original fields of the child must still be present.
        assertEquals("child", resolvedMap.get("value"));
    }
}
