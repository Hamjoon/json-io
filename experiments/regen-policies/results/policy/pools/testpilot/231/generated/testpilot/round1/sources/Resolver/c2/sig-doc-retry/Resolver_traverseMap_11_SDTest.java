package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code Resolver#traverseMap(JsonObject)} method.
 * The test builds a small JSON‑object graph that uses the {@code @id}/{@code @ref}
 * mechanism. After invoking {@code traverseMap} the reference should be resolved
 * to the original object instance.
 *
 * The original test tried to instantiate {@code Resolver} directly, but
 * {@code Resolver} is abstract.  Instead we create a concrete {@code JsonReader}
 * (which extends {@code Resolver}) and invoke the protected method on that
 * instance via reflection.
 */
public class Resolver_traverseMap_11_SDTest {

    @Test
    public void testTraverseMap() throws Exception {
        // -----------------------------------------------------------------
        // Build a JsonObject that contains an object with an @id and another
        // object that references it via @ref
        // -----------------------------------------------------------------
        JsonObject objWithId = new JsonObject();
        objWithId.put("@id", "1");
        objWithId.put("name", "first");

        JsonObject refObj = new JsonObject();
        refObj.put("@ref", "1");

        JsonObject root = new JsonObject();
        root.put("obj", objWithId);
        root.put("ref", refObj);

        // -----------------------------------------------------------------
        // Create a concrete Resolver – JsonReader is a concrete subclass of
        // Resolver.  The JSON string is irrelevant because we will invoke the
        // protected method manually; we just need a valid instance.
        // -----------------------------------------------------------------
        JsonReader jsonReader = new JsonReader(new StringReader("{}"));

        // -----------------------------------------------------------------
        // Access the protected traverseMap method via reflection
        // -----------------------------------------------------------------
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
        traverseMap.setAccessible(true);

        // -----------------------------------------------------------------
        // Invoke traverseMap on the root JsonObject
        // -----------------------------------------------------------------
        traverseMap.invoke(jsonReader, root);

        // -----------------------------------------------------------------
        // After traversal the "@ref" entry should have been replaced with the
        // actual object instance that carries the matching @id.
        // -----------------------------------------------------------------
        Object resolved = root.get("ref");
        assertSame("The @ref entry should resolve to the original object with @id='1'",
                objWithId, resolved);
    }
}
