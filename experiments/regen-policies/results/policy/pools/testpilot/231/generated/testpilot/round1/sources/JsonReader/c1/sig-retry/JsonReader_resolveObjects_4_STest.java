package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonReader_resolveObjects_4_STest {

    /**
     * Subclass that makes the protected {@code resolveObjects} method public for testing.
     * The {@link JsonReader} constructor that accepts a {@link ReadOptions} is used.
     * A minimal {@link ReadOptions} instance is created with an empty JSON source – the
     * source is never read because we invoke {@code resolveObjects} directly with a
     * manually‑constructed {@link JsonObject} graph.
     */
    private static class TestJsonReader extends JsonReader {
        TestJsonReader() {
            // JsonReader now expects a ReadOptions instance; we give it a dummy reader.
            super(new ReadOptions(new StringReader("{}")));
        }

        @Override
        public Object resolveObjects(JsonObject rootObj, Type rootType) {
            // Expose the protected implementation for the test.
            return super.resolveObjects(rootObj, rootType);
        }
    }

    @Test
    public void testResolveObjects() {
        // Build a JSON object graph that contains an $id/$ref pair.
        JsonObject child = new JsonObject();
        child.put("$id", 1L);                 // assign an identity to the object
        child.put("value", "hello");          // payload

        JsonObject ref = new JsonObject();
        ref.put("$ref", 1L);                  // reference the object with $id == 1

        JsonObject root = new JsonObject();
        root.put("obj", child);               // the real object
        root.put("refObj", ref);               // a reference to the same object

        // Use the test subclass to invoke the protected method.
        TestJsonReader reader = new TestJsonReader();
        Object resolved = reader.resolveObjects(root, Object.class);

        // The result should be a Map (the default deserialization target for Object.class).
        assertTrue("Result should be a Map", resolved instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) resolved;

        Object obj = map.get("obj");
        Object refObj = map.get("refObj");

        // The reference should have been resolved to the same instance as the original object.
        assertSame("Reference should resolve to the same instance as the original object", obj, refObj);

        // Verify that the payload is still intact.
        assertTrue("Resolved object should be a Map", obj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> objMap = (Map<String, Object>) obj;
        assertEquals("Payload value should be preserved after resolution", "hello", objMap.get("value"));
    }
}
