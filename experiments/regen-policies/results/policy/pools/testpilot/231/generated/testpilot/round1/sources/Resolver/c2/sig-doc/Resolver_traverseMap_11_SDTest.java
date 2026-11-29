package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code Resolver#traverseMap(JsonObject)} method.
 * The test builds a small JSON‑object graph that uses the {@code @id}/{@code @ref}
 * mechanism. After invoking {@code traverseMap} the reference should be resolved
 * to the original object instance.
 */
public class Resolver_traverseMap_11_SDTest {

    @Test
    public void testTraverseMap() throws Exception {
        // Build a JsonObject that contains an object with an @id and another object that references it via @ref
        JsonObject objWithId = new JsonObject();
        objWithId.put("@id", "1");
        objWithId.put("name", "first");

        JsonObject refObj = new JsonObject();
        refObj.put("@ref", "1");

        JsonObject root = new JsonObject();
        root.put("obj", objWithId);
        root.put("ref", refObj);

        // Create a Resolver instance
        Resolver resolver = new Resolver();

        // Access the protected traverseMap method via reflection
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
        traverseMap.setAccessible(true);

        // Invoke traverseMap on the root JsonObject
        traverseMap.invoke(resolver, root);

        // After traversal the "@ref" entry should have been replaced with the actual object instance
        Object resolved = root.get("ref");
        assertSame("The @ref entry should resolve to the original object with @id='1'", objWithId, resolved);
    }
}
