package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Injector;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_STest {

    /**
     * A thin subclass that makes the protected {@code traverseMap} method public for testing.
     * It also provides a no‑op implementation of the abstract {@code assignField} method required by {@link Resolver}.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            // The Resolver constructor expects (ReadOptions, ReferenceTracker, Converter)
            // Passing {@code null} for each is acceptable for this test because we never use them.
            super((ReadOptions) null, (ReferenceTracker) null, (Converter) null);
        }

        @Override
        protected void assignField(JsonObject jsonObj, Injector injector, Object target) {
            // No‑op – the test only needs {@code traverseMap} to work, not field assignment.
        }

        public void publicTraverseMap(JsonObject jsonObj) {
            super.traverseMap(jsonObj);
        }
    }

    @Test
    public void testTraverseMap() throws Exception {
        // Arrange – create a resolver and inject a reference map containing id 1 -> "resolvedValue"
        TestResolver resolver = new TestResolver();

        // Resolver has a private field named "objects" that stores id → object mappings.
        Field objectsField = Resolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Long, Object> objectsMap = (Map<Long, Object>) objectsField.get(resolver);
        if (objectsMap == null) {
            objectsMap = new HashMap<>();
            objectsField.set(resolver, objectsMap);
        }
        objectsMap.put(1L, "resolvedValue");

        // Build a JsonObject that contains a $ref entry pointing to id 1
        JsonObject childRef = new JsonObject();
        childRef.put("$ref", 1L);

        // Parent JsonObject that holds the reference object
        JsonObject parent = new JsonObject();
        parent.put("child", childRef);

        // Act – invoke the protected method via the public wrapper
        resolver.publicTraverseMap(parent);

        // Assert – the reference should have been replaced with the actual object from the map
        Object result = parent.get("child");
        assertEquals("resolvedValue", result);
    }
}
