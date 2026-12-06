package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit test for {@link Resolver#traverseJsonObject(JsonObject)}.
 *
 * The test creates a minimal {@link JsonObject}, runs it through a concrete
 * {@link Resolver} implementation that only overrides the abstract methods,
 * and verifies that:
 * <ul>
 *   <li>The {@code traverseSpecificType} hook is invoked (it sets a sentinel
 *       target value).</li>
 *   <li>The returned value is the sentinel value.</li>
 *   <li>The {@code JsonObject} is marked as finished after traversal.</li>
 * </ul>
 */
public class Resolver_traverseJsonObject_5_SBTest {

    /**
     * Simple concrete {@link Resolver} used only for this test.
     * <p>
     * It provides a no‑op implementation of the abstract {@code assignField}
     * method and a public override of {@code traverseSpecificType} that sets a
     * known target value on the supplied {@link JsonObject}.
     * </p>
     */
    private static class TestResolver extends Resolver {
        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object value) {
            // No field assignment is required for this test.
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            // Simulate processing of the JsonObject by assigning a sentinel value.
            jsonObj.setTarget("processed");
        }
    }

    @Test
    public void testTraverseJsonObject() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a fresh JsonObject that is not a reference and not
        // finished.  The default constructor creates an empty instance with
        // target == null and the finished flag cleared.
        // -----------------------------------------------------------------
        JsonObject root = new JsonObject();
        root.setTarget(null);               // ensure no pre‑existing target

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        TestResolver resolver = new TestResolver();
        Object result = resolver.traverseJsonObject(root);

        // -----------------------------------------------------------------
        // Assert – the resolver should have called traverseSpecificType,
        // which sets the target to the sentinel value, and the method should
        // return that same value.
        // -----------------------------------------------------------------
        assertEquals("processed", result);

        // The JsonObject should now be marked as finished by the resolver
        // logic.  The field is package‑private in the library, so we access it
        // via reflection to keep the test robust against visibility changes.
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        boolean isFinished = (boolean) finishedField.get(root);
        assertTrue("JsonObject should be marked finished after traversal", isFinished);
    }
}
