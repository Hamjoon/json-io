package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SBTest {

    /**
     * A thin subclass of {@link Resolver} that overrides the
     * {@code traverseSpecificType} hook so we can control the
     * traversal without needing a full JSON payload.  The overridden
     * method simply marks the supplied {@link JsonObject} as finished
     * and assigns a known target value.
     */
    private static class TestResolver extends Resolver {
        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // Simulate processing of the JsonObject.
            // Assign a deterministic target and mark it finished so the loop ends.
            jsonObj.target = "processed";
            jsonObj.isFinished = true;
        }
    }

    @Test
    public void testTraverseJsonObject() {
        // Arrange – create a fresh JsonObject that is not finished and has no target.
        JsonObject root = new JsonObject();
        root.isFinished = false;
        root.target = null;   // explicit, though default is null.

        // Act – invoke the method under test.
        TestResolver resolver = new TestResolver();
        Object result = resolver.traverseJsonObject(root);

        // Assert – the returned value should be the target we set in the hook.
        assertEquals("processed", result);
        // The JsonObject should now be marked finished and hold the same target.
        assertTrue("JsonObject should be marked finished", root.isFinished);
        assertEquals("processed", root.target);
    }
}
