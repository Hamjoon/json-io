package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code resolveObjects(JsonObject, Type)} method of {@link JsonReader}.
 * The test creates a small JSON‑object graph that uses the $id/$ref mechanism
 * (used by json‑io for object identity) and verifies that the reference is correctly
 * resolved to the original object instance.
 */
public class JsonReader_resolveObjects_4_STest {

    /**
     * Subclass exposing the protected {@code resolveObjects} method for testing.
     */
    private static class TestReader extends JsonReader {
        TestReader() {
            // JsonReader does not have a constructor that accepts a Reader directly in this version.
            // It does have a constructor that accepts a {@link ReadOptions} instance.
            // An empty {@code ReadOptions} is sufficient because we will invoke
            // {@code resolveObjects} directly on a manually‑constructed {@link JsonObject} tree.
            super(new ReadOptions());
        }

        Object callResolve(JsonObject rootObj, Type rootType) {
            // The protected method is invoked directly.
            return super.resolveObjects(rootObj, rootType);
        }
    }

    @Test
    public void testResolveObjects() {
        // Build a JsonObject graph that uses $id / $ref.
        // child object with $id = 1
        JsonObject child = new JsonObject();
        child.put("$id", 1);
        child.put("value", "child");

        // reference object that points to $id = 1
        JsonObject ref = new JsonObject();
        ref.put("$ref", 1);

        // root object containing both the real object and the reference
        JsonObject root = new JsonObject();
        root.put("obj", child);
        root.put("ref", ref);

        // Use the test subclass to call the protected method.
        TestReader reader = new TestReader();
        Object resolved = reader.callResolve(root, Object.class);

        // The result should be a JsonObject (the same instance as root)
        assertTrue("Result should be a JsonObject", resolved instanceof JsonObject);
        JsonObject resolvedRoot = (JsonObject) resolved;

        // After resolution, the "ref" entry must be the same instance as "obj"
        Object objValue = resolvedRoot.get("obj");
        Object refValue = resolvedRoot.get("ref");
        assertSame("The $ref should resolve to the original object instance", objValue, refValue);

        // Verify the content of the resolved object
        assertTrue("Resolved object should be a JsonObject", objValue instanceof JsonObject);
        JsonObject resolvedChild = (JsonObject) objValue;
        assertEquals("child", resolvedChild.get("value"));
    }
}
