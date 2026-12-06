package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests the protected {@code Resolver.traverseSpecificType(JsonObject)} method.
 * The test uses a concrete subclass of {@code Resolver} that overrides the
 * traversal methods to record which one was invoked.
 */
public class Resolver_traverseSpecificType_6_SBTest {

    /** Simple subclass that records which traversal method is called. */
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

        /** Required abstract method from {@link Resolver}. */
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            // For the purpose of this test we do not need any real resolution logic.
            return null;
        }

        /** Exposes the protected method for testing. */
        void invokeTraverseSpecificType(JsonObject jsonObj) {
            super.traverseSpecificType(jsonObj);
        }
    }

    @Test
    public void testTraverseSpecificType() {
        TestResolver resolver = new TestResolver();

        // ----- ARRAY branch -----
        JsonObject arrayObj = Mockito.mock(JsonObject.class);
        Mockito.when(arrayObj.isArray()).thenReturn(true);
        Mockito.when(arrayObj.isCollection()).thenReturn(false);
        Mockito.when(arrayObj.isMap()).thenReturn(false);
        resolver.invokeTraverseSpecificType(arrayObj);
        assertEquals("array", resolver.lastCalled);
        resolver.lastCalled = null; // reset

        // ----- COLLECTION branch -----
        JsonObject collObj = Mockito.mock(JsonObject.class);
        Mockito.when(collObj.isArray()).thenReturn(false);
        Mockito.when(collObj.isCollection()).thenReturn(true);
        Mockito.when(collObj.isMap()).thenReturn(false);
        resolver.invokeTraverseSpecificType(collObj);
        assertEquals("collection", resolver.lastCalled);
        resolver.lastCalled = null; // reset

        // ----- MAP branch -----
        JsonObject mapObj = Mockito.mock(JsonObject.class);
        Mockito.when(mapObj.isArray()).thenReturn(false);
        Mockito.when(mapObj.isCollection()).thenReturn(false);
        Mockito.when(mapObj.isMap()).thenReturn(true);
        resolver.invokeTraverseSpecificType(mapObj);
        assertEquals("map", resolver.lastCalled);
        resolver.lastCalled = null; // reset

        // ----- OBJECT (default) branch -----
        JsonObject obj = Mockito.mock(JsonObject.class);
        Mockito.when(obj.isArray()).thenReturn(false);
        Mockito.when(obj.isCollection()).thenReturn(false);
        Mockito.when(obj.isMap()).thenReturn(false);
        resolver.invokeTraverseSpecificType(obj);
        assertEquals("object", resolver.lastCalled);
    }
}
