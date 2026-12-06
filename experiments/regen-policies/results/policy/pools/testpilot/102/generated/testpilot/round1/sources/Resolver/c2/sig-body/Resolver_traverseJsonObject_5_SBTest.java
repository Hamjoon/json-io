package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code Resolver#traverseJsonObject(JsonObject)} method.
 * The test creates a minimal {@code JsonObject} instance, injects the
 * required internal state into a {@code Resolver} instance via reflection,
 * invokes the method and verifies that the returned target is the one
 * stored in the {@code JsonObject} and that the object was recorded in the
 * resolver's visited map.
 */
public class Resolver_traverseJsonObject_5_SBTest {

    @Test
    public void testTraverseJsonObject() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a simple JsonObject that will act as the root.
        // ------------------------------------------------------------
        JsonObject root = new JsonObject();               // use the public no‑arg ctor
        // The fields used by Resolver are package‑private, so we set them via reflection.
        setField(root, "isFinished", false);
        String expectedTarget = "the‑result";
        setField(root, "target", expectedTarget);

        // ------------------------------------------------------------
        // 2. Create a Resolver instance.  The constructor that JsonReader
        //    normally uses takes a JsonReader, but for this unit test we
        //    can pass null – the resolver will not need the reader for the
        //    part we are exercising.
        // ------------------------------------------------------------
        Resolver resolver = new Resolver(null);

        // ------------------------------------------------------------
        // 3. Initialise the private fields that the algorithm relies on:
        //    - stack : a Deque<JsonObject>
        //    - visited : a Map<JsonObject,Object>
        // ------------------------------------------------------------
        Deque<JsonObject> stack = new ArrayDeque<>();
        Map<JsonObject, Object> visited = new IdentityHashMap<>();

        setField(resolver, "stack", stack);
        setField(resolver, "visited", visited);

        // ------------------------------------------------------------
        // 4. Invoke the method under test.
        // ------------------------------------------------------------
        Object result = resolver.traverseJsonObject(root);

        // ------------------------------------------------------------
        // 5. Verify the outcome.
        // ------------------------------------------------------------
        assertEquals("Returned target should be the one stored in the JsonObject",
                     expectedTarget, result);

        // The resolver should have recorded the root in its visited map.
        assertTrue("Root JsonObject must be present in the visited map after traversal",
                   visited.containsKey(root));
    }

    /**
     * Utility that sets a (possibly non‑public) field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
