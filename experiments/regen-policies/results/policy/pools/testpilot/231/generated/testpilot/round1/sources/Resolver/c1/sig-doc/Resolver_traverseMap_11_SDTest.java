package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_traverseMap_11_SDTest {

    /**
     * A concrete Resolver that exposes the protected {@code traverseMap} method
     * and records whether {@code traverseArray} was invoked during the traversal.
     */
    private static class TestResolver extends Resolver {
        private boolean arrayVisited = false;

        /** Expose the protected method for testing. */
        void callTraverseMap(JsonObject obj) {
            super.traverseMap(obj);
        }

        /** Override to capture the call when a JsonArray is encountered. */
        @Override
        protected void traverseArray(JsonArray jsonArray) {
            arrayVisited = true;
            // delegate to the original implementation to keep normal behaviour
            super.traverseArray(jsonArray);
        }

        boolean isArrayVisited() {
            return arrayVisited;
        }
    }

    @Test
    public void testTraverseMap() {
        // Arrange: create a Resolver and a JsonObject containing a JsonArray.
        TestResolver resolver = new TestResolver();

        JsonObject root = new JsonObject();
        JsonArray innerArray = new JsonArray();
        innerArray.add("element1");
        innerArray.add("element2");
        root.put("myArray", innerArray);

        // Act: invoke the protected traverseMap via the public wrapper.
        resolver.callTraverseMap(root);

        // Assert: the overridden traverseArray should have been called.
        assertTrue("Resolver.traverseMap should delegate to traverseArray for JsonArray values",
                resolver.isArrayVisited());
    }
}
