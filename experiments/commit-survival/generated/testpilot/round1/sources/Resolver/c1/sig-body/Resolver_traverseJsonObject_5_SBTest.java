package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SBTest {

    /**
     * A thin subclass of {@link Resolver} that overrides {@code traverseSpecificType}
     * to set a known target on the supplied {@link JsonObject}. This allows us to
     * verify that {@code traverseJsonObject} correctly processes the root object
     * and returns the value stored in {@code JsonObject#getTarget()}.
     */
    private static class TestResolver extends Resolver {
        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // Simulate processing of the JsonObject by assigning a sentinel value.
            jsonObj.setTarget("processed");
        }
    }

    @Test
    public void testTraverseJsonObject() {
        // Arrange – create a fresh JsonObject that is not a reference and not finished.
        JsonObject root = new JsonObject(null, null);
        root.isReference = false;   // ensure the resolver will not skip it
        root.isFinished = false;   // ensure the resolver will process it
        root.setTarget(null);      // no target before processing

        // Act – invoke the method under test.
        TestResolver resolver = new TestResolver();
        Object result = resolver.traverseJsonObject(root);

        // Assert – the resolver should have called traverseSpecificType,
        // which sets the target to the sentinel value, and the method should
        // return that same value.
        assertEquals("processed", result);
        // The JsonObject should now be marked as finished by the resolver logic.
        assertTrue("JsonObject should be marked finished after traversal", root.isFinished);
    }
}
