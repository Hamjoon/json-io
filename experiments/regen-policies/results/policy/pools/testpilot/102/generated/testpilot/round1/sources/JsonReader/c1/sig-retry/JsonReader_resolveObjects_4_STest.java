package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonReader_resolveObjects_4_STest {

    /**
     * Subclass JsonReader to expose the protected {@code resolveObjects} method.
     * The JsonReader class does not provide a no‑arg constructor, so we use the
     * {@link JsonReader#JsonReader(ReadOptions)} constructor with a default
     * {@link ReadOptions} instance.
     */
    private static class TestJsonReader extends JsonReader {
        TestJsonReader() {
            super(new ReadOptions());   // use a valid constructor
        }

        @SuppressWarnings("unchecked")
        public <T> T resolve(JsonObject root, Type type) {
            // Directly delegate to the protected method we want to test.
            return super.resolveObjects(root, type);
        }
    }

    @Test
    public void testResolveObjects() {
        // Build a simple JsonObject that represents {"value":123}
        JsonObject root = new JsonObject();
        root.put("value", 123);

        // Resolve the JsonObject back to a Java object (a Map in this case)
        TestJsonReader reader = new TestJsonReader();
        Object result = reader.resolve(root, Object.class);

        // The result should be a Map containing the same entry we put in.
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("Map should contain the expected entry", 123, map.get("value"));
    }
}
