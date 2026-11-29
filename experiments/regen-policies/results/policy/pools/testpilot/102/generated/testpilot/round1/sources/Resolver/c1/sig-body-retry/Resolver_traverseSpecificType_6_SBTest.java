package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected Resolver.traverseSpecificType(JsonObject) method.
 * The test creates a concrete subclass of Resolver that overrides the
 * traversal methods to record which one was invoked.  A Mockito mock
 * JsonObject is used to simulate the different JSON node types.
 */
public class Resolver_traverseSpecificType_6_SBTest {

    /** Simple concrete Resolver that records which traversal method was called. */
    private static class TestResolver extends Resolver {
        String lastCalled = null;

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            lastCalled = "array";
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            lastCalled = "collection";
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            lastCalled = "map";
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            lastCalled = "object";
        }

        /* -----------------------------------------------------------------
         * The abstract resolve* methods from Resolver must be implemented.
         * For the purpose of this test they can simply return null.
         * ----------------------------------------------------------------- */
        @Override
        public Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        @Override
        public Object resolveCollection(Type type, List<Object> list) {
            return null;
        }

        @Override
        public Object resolveMap(Type type, Map<String, Object> map) {
            return null;
        }

        @Override
        public Object resolveObject(Type type, Map<String, Object> map) {
            return null;
        }

        /** Expose the protected method for testing. */
        void invokeTraverseSpecificType(JsonObject jsonObj) {
            super.traverseSpecificType(jsonObj);
        }
    }

    @Test
    public void testTraverseSpecificType() {
        TestResolver resolver = new TestResolver();

        // ----- ARRAY -----
        JsonObject arrayJson = Mockito.mock(JsonObject.class);
        Mockito.when(arrayJson.isArray()).thenReturn(true);
        Mockito.when(arrayJson.isCollection()).thenReturn(false);
        Mockito.when(arrayJson.isMap()).thenReturn(false);
        resolver.invokeTraverseSpecificType(arrayJson);
        assertEquals("array", resolver.lastCalled);

        // ----- COLLECTION -----
        JsonObject collJson = Mockito.mock(JsonObject.class);
        Mockito.when(collJson.isArray()).thenReturn(false);
        Mockito.when(collJson.isCollection()).thenReturn(true);
        Mockito.when(collJson.isMap()).thenReturn(false);
        resolver.invokeTraverseSpecificType(collJson);
        assertEquals("collection", resolver.lastCalled);

        // ----- MAP -----
        JsonObject mapJson = Mockito.mock(JsonObject.class);
        Mockito.when(mapJson.isArray()).thenReturn(false);
        Mockito.when(mapJson.isCollection()).thenReturn(false);
        Mockito.when(mapJson.isMap()).thenReturn(true);
        resolver.invokeTraverseSpecificType(mapJson);
        assertEquals("map", resolver.lastCalled);

        // ----- OBJECT (fallback) -----
        JsonObject objJson = Mockito.mock(JsonObject.class);
        Mockito.when(objJson.isArray()).thenReturn(false);
        Mockito.when(objJson.isCollection()).thenReturn(false);
        Mockito.when(objJson.isMap()).thenReturn(false);
        resolver.invokeTraverseSpecificType(objJson);
        assertEquals("object", resolver.lastCalled);
    }
}
