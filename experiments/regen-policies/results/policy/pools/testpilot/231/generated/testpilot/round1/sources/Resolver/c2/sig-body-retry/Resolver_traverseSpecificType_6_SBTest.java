package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests the protected Resolver.traverseSpecificType(JsonObject) method.
 * The test uses a concrete subclass of Resolver that overrides the four
 * traversal methods and records which one was invoked.
 */
public class Resolver_traverseSpecificType_6_SBTest {

    /** Simple Resolver subclass that records the last traversal method invoked. */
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
         * The Resolver class is abstract and defines several abstract
         * resolve* methods.  For the purpose of this test we provide trivial
         * implementations that simply return null.  This satisfies the
         * compiler without affecting the behaviour under test.
         * ----------------------------------------------------------------- */
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        @Override
        protected Object resolveCollection(Type type, List<Object> list) {
            return null;
        }

        @Override
        protected Object resolveMap(Type type, Map<String, Object> map) {
            return null;
        }

        @Override
        protected Object resolveObject(Type type, Map<String, Object> map) {
            return null;
        }
    }

    @Test
    public void testTraverseSpecificType() throws Exception {
        // Create the test resolver instance.
        TestResolver resolver = new TestResolver();

        // Obtain the protected method via reflection.
        Method traverseSpecificType = Resolver.class
                .getDeclaredMethod("traverseSpecificType", JsonObject.class);
        traverseSpecificType.setAccessible(true);

        // Helper to invoke the method and assert the expected branch.
        java.util.function.BiConsumer<JsonObject, String> invokeAndCheck = (jsonObj, expected) -> {
            try {
                // Reset state before each call.
                resolver.lastCalled = null;
                traverseSpecificType.invoke(resolver, jsonObj);
                assertEquals("Expected traversal for " + expected, expected, resolver.lastCalled);
            } catch (Exception e) {
                fail("Reflection invocation failed: " + e);
            }
        };

        // ---- ARRAY branch -------------------------------------------------
        JsonObject arrayJson = Mockito.mock(JsonObject.class);
        Mockito.when(arrayJson.isArray()).thenReturn(true);
        Mockito.when(arrayJson.isCollection()).thenReturn(false);
        Mockito.when(arrayJson.isMap()).thenReturn(false);
        invokeAndCheck.accept(arrayJson, "array");

        // ---- COLLECTION branch --------------------------------------------
        JsonObject collJson = Mockito.mock(JsonObject.class);
        Mockito.when(collJson.isArray()).thenReturn(false);
        Mockito.when(collJson.isCollection()).thenReturn(true);
        Mockito.when(collJson.isMap()).thenReturn(false);
        invokeAndCheck.accept(collJson, "collection");

        // ---- MAP branch ----------------------------------------------------
        JsonObject mapJson = Mockito.mock(JsonObject.class);
        Mockito.when(mapJson.isArray()).thenReturn(false);
        Mockito.when(mapJson.isCollection()).thenReturn(false);
        Mockito.when(mapJson.isMap()).thenReturn(true);
        invokeAndCheck.accept(mapJson, "map");

        // ---- OBJECT branch -------------------------------------------------
        JsonObject objJson = Mockito.mock(JsonObject.class);
        Mockito.when(objJson.isArray()).thenReturn(false);
        Mockito.when(objJson.isCollection()).thenReturn(false);
        Mockito.when(objJson.isMap()).thenReturn(false);
        invokeAndCheck.accept(objJson, "object");
    }
}
