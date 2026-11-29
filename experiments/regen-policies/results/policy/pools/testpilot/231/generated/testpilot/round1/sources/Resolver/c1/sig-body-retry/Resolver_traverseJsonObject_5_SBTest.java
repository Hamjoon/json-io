package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * Unit test for {@link Resolver#traverseJsonObject(JsonObject)}.
 * The test creates a minimal {@link JsonObject} instance, supplies a custom
 * {@link Resolver} that overrides the type‑specific traversal logic, and
 * verifies that the returned target object is the one set by the overridden
 * method.
 */
public class Resolver_traverseJsonObject_5_SBTest {

    /**
     * A thin subclass of {@link Resolver} that overrides the internal
     * {@code traverseSpecificType} method. The overridden method simply
     * assigns a known sentinel value to the {@code target} field of the
     * supplied {@link JsonObject} and marks it as finished.
     *
     * Because {@link Resolver} is abstract, we also provide trivial
     * implementations for all other abstract methods required by the
     * class hierarchy.
     */
    private static class TestResolver extends Resolver {

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            try {
                // Set the target to a sentinel value.
                Field targetField = JsonObject.class.getDeclaredField("target");
                targetField.setAccessible(true);
                targetField.set(jsonObj, "sentinel-value");

                // Mark the object as finished so the loop will skip it next time.
                Field finishedField = JsonObject.class.getDeclaredField("isFinished");
                finishedField.setAccessible(true);
                finishedField.setBoolean(jsonObj, true);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // --------------------------------------------------------------------
        // Minimal stub implementations for the abstract methods of Resolver.
        // They are not used by this particular test, so they simply return
        // null or the supplied argument where appropriate.
        // --------------------------------------------------------------------
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            return list;
        }

        @Override
        protected Object resolveObject(Type type, Map<String, Object> map) {
            return map;
        }

        @Override
        protected Object resolveMap(Type type, Map<Object, Object> map) {
            return map;
        }

        @Override
        protected Object resolveEnum(Type type, String name) {
            return null;
        }

        @Override
        protected Object resolveClass(Type type, String className) {
            return null;
        }

        @Override
        protected Object resolveReference(Type type, Object reference) {
            return reference;
        }

        @Override
        protected Object resolvePrimitive(Type type, Object value) {
            return value;
        }

        @Override
        protected Object resolveString(Type type, String value) {
            return value;
        }

        @Override
        protected Object resolveNumber(Type type, Number value) {
            return value;
        }

        @Override
        protected Object resolveBoolean(Type type, Boolean value) {
            return value;
        }

        @Override
        protected Object resolveNull(Type type) {
            return null;
        }
    }

    @Test
    public void testTraverseJsonObject() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a minimal JsonObject instance that the Resolver can
        // process.  All fields are set via reflection because JsonObject does
        // not expose a public API for test construction.
        // --------------------------------------------------------------------
        JsonObject root = new JsonObject();

        // Ensure the object is not marked as finished initially.
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(root, false);

        // The target field starts as null.
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(root, null);

        // --------------------------------------------------------------------
        // Act – invoke the method under test using the custom resolver.
        // --------------------------------------------------------------------
        Resolver resolver = new TestResolver();
        Object result = resolver.traverseJsonObject(root);

        // --------------------------------------------------------------------
        // Assert – the returned object must be the sentinel value set by the
        // overridden traverseSpecificType method.
        // --------------------------------------------------------------------
        assertEquals("sentinel-value", result);
        // Also verify that the root object's target field was indeed updated.
        assertEquals("sentinel-value", targetField.get(root));
    }
}
