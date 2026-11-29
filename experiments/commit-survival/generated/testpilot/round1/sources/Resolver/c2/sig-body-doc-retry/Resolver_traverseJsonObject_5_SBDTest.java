package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SBDTest {

    /**
     * A thin subclass of {@link Resolver} that overrides the
     * {@code traverseSpecificType} hook. The overridden method simply
     * injects a known marker object into the {@link JsonObject}'s
     * internal {@code target} field. After {@code traverseJsonObject}
     * finishes we can verify that the marker is present, proving that
     * the traversal loop exercised the hook exactly once for the root
     * object.
     *
     * The {@link Resolver} class is abstract and requires an implementation
     * of {@code assignField}. For the purpose of this test the method can
     * be a no‑op because the test never triggers field assignment.
     */
    private static class TestResolver extends Resolver {

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object value) {
            // No‑op – the test does not need field assignment.
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            try {
                // The JsonObject implementation stores the created Java object
                // in a private field called "target".  We set it via reflection.
                Field targetField = JsonObject.class.getDeclaredField("target");
                targetField.setAccessible(true);
                targetField.set(jsonObj, "handled-by-test");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testTraverseJsonObject() throws Exception {
        // Arrange – create a minimal JsonObject that is not a reference and not finished.
        JsonObject root = new JsonObject();
        // The default constructor creates an empty map; we add a dummy entry so the object is non‑empty.
        root.put("dummy", "value");

        // Act – run the traversal using our TestResolver.
        TestResolver resolver = new TestResolver();
        Object result = resolver.traverseJsonObject(root);

        // Assert – the returned object should be the same as root.getTarget()
        // and must contain the marker we injected in traverseSpecificType.
        assertSame("The method should return the root's target object", root.getTarget(), result);
        assertEquals("The target should be the marker set by the overridden hook",
                "handled-by-test", result);
    }
}
