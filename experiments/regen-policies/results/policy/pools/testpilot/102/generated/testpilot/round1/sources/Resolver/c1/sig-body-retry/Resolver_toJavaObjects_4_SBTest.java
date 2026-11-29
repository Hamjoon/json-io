package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.Answers;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link Resolver#toJavaObjects(JsonObject, Type)} method.
 */
public class Resolver_toJavaObjects_4_SBTest {

    /** Simple POJO used for the conversion test. */
    public static class MyBean {
        public String name = "test";
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a mock JsonObject that mimics the state expected by
        //    Resolver#toJavaObjects for a "fresh" root object.
        // ------------------------------------------------------------
        JsonObject mockRoot = mock(JsonObject.class);

        // The object is not a reference and not already finished.
        when(mockRoot.isReference()).thenReturn(false);
        when(mockRoot.isFinished()).thenReturn(false);

        // No explicit type hint in the JSON, so getType() returns null.
        when(mockRoot.getType()).thenReturn(null);

        // No target instance has been created yet.
        when(mockRoot.getTarget()).thenReturn(null);

        // ------------------------------------------------------------
        // 2. Create a mock of Resolver that calls real methods by default.
        //    This allows us to stub the internal helper methods while
        //    exercising the actual toJavaObjects logic.
        // ------------------------------------------------------------
        Resolver resolver = Mockito.mock(Resolver.class, Answers.CALLS_REAL_METHODS);

        // Stub createInstance to return a fresh MyBean instance.
        MyBean createdInstance = new MyBean();
        doReturn(createdInstance).when(resolver).createInstance(mockRoot);

        // Stub traverseJsonObject to simply return the instance that was
        // created – this mimics a successful traversal without needing
        // the full JSON‑object graph.
        doReturn(createdInstance).when(resolver).traverseJsonObject(mockRoot);

        // ------------------------------------------------------------
        // 3. Invoke the method under test.
        // ------------------------------------------------------------
        MyBean result = resolver.toJavaObjects(mockRoot, MyBean.class);

        // ------------------------------------------------------------
        // 4. Verify the expected interactions and outcome.
        // ------------------------------------------------------------
        // The returned object must be the instance we supplied.
        assertSame("Resolver should return the instance produced by traverseJsonObject",
                createdInstance, result);

        // The resolver must have set the type on the JsonObject because
        // the JSON did not contain an explicit type hint.
        verify(mockRoot, times(1)).setType((Type) MyBean.class);

        // Ensure that the helper methods were called exactly once.
        verify(resolver, times(1)).createInstance(mockRoot);
        verify(resolver, times(1)).traverseJsonObject(mockRoot);
    }
}
