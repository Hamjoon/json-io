package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonObject;
import com.cedarsoftware.util.io.JsonArray;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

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
            // No need to delegate to super – the default implementation is abstract.
        }

        boolean isArrayVisited() {
            return arrayVisited;
        }

        /* -----------------------------------------------------------------
         *  Minimal implementations of the abstract methods required by
         *  Resolver.  They simply return the supplied value unchanged.
         * ----------------------------------------------------------------- */
        @Override
        public Object resolveObject(Object obj, Type type) {
            return obj;
        }

        @Override
        public Object resolveArray(Type type, List<Object> list) {
            return list;
        }

        @Override
        public Object resolveMap(Type type, Map<String, Object> map) {
            return map;
        }

        @Override
        public Object resolveEnum(Type type, String name) {
            return name;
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
