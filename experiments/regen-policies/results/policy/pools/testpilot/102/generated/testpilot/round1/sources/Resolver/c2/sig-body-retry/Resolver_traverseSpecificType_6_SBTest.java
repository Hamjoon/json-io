package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected Resolver.traverseSpecificType(JsonObject) method.
 * The test uses a concrete subclass that records which specific traversal
 * method is invoked based on the JsonObject type flags.
 */
public class Resolver_traverseSpecificType_6_SBTest {

    /** Concrete Resolver that records which delegate method is called. */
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
         * The abstract Resolver class requires implementations for the
         * resolve* methods.  For the purpose of this test they can simply
         * return null (or do nothing) because they are never invoked.
         * ----------------------------------------------------------------- */
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        @Override
        protected Object resolveCollection(Type type, Collection<Object> collection) {
            return null;
        }

        @Override
        protected Object resolveMap(Type type, Map<Object, Object> map) {
            return null;
        }

        @Override
        protected Object resolveObject(Type type, Object obj) {
            return null;
        }

        /** Expose the protected method for testing. */
        public void callTraverseSpecificType(JsonObject jsonObj) {
            super.traverseSpecificType(jsonObj);
        }
    }

    @Test
    public void testTraverseSpecificType() {
        TestResolver resolver = new TestResolver();

        // ---------- array case ----------
        JsonObject jsonArray = Mockito.mock(JsonObject.class);
        Mockito.when(jsonArray.isArray()).thenReturn(true);
        Mockito.when(jsonArray.isCollection()).thenReturn(false);
        Mockito.when(jsonArray.isMap()).thenReturn(false);
        resolver.callTraverseSpecificType(jsonArray);
        assertEquals("array", resolver.lastCalled);

        // ---------- collection case ----------
        JsonObject jsonColl = Mockito.mock(JsonObject.class);
        Mockito.when(jsonColl.isArray()).thenReturn(false);
        Mockito.when(jsonColl.isCollection()).thenReturn(true);
        Mockito.when(jsonColl.isMap()).thenReturn(false);
        resolver.callTraverseSpecificType(jsonColl);
        assertEquals("collection", resolver.lastCalled);

        // ---------- map case ----------
        JsonObject jsonMap = Mockito.mock(JsonObject.class);
        Mockito.when(jsonMap.isArray()).thenReturn(false);
        Mockito.when(jsonMap.isCollection()).thenReturn(false);
        Mockito.when(jsonMap.isMap()).thenReturn(true);
        resolver.callTraverseSpecificType(jsonMap);
        assertEquals("map", resolver.lastCalled);

        // ---------- object (fallback) case ----------
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.isArray()).thenReturn(false);
        Mockito.when(jsonObj.isCollection()).thenReturn(false);
        Mockito.when(jsonObj.isMap()).thenReturn(false);
        resolver.callTraverseSpecificType(jsonObj);
        assertEquals("object", resolver.lastCalled);

        // ---------- precedence: array over collection ----------
        JsonObject jsonBoth = Mockito.mock(JsonObject.class);
        Mockito.when(jsonBoth.isArray()).thenReturn(true);
        Mockito.when(jsonBoth.isCollection()).thenReturn(true);
        Mockito.when(jsonBoth.isMap()).thenReturn(false);
        resolver.callTraverseSpecificType(jsonBoth);
        // The method checks isArray first, so "array" should be recorded.
        assertEquals("array", resolver.lastCalled);
    }
}
