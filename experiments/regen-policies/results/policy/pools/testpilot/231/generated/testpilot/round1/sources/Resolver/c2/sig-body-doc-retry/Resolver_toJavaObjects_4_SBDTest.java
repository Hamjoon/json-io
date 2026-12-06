package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_toJavaObjects_4_SBDTest {

    /**
     * A minimal concrete implementation of the abstract {@link Resolver} class.
     * All abstract methods are given trivial implementations so that the class can be
     * instantiated and spied on in the test.
     */
    private static class ConcreteResolver extends Resolver {
        @Override
        protected Object createInstance(JsonObject jsonObject) throws Exception {
            // The real implementation is not needed – the test stubs this method.
            return null;
        }

        @Override
        protected Object traverseJsonObject(JsonObject jsonObject) throws Exception {
            // The real implementation is not needed – the test stubs this method.
            return null;
        }

        @Override
        protected Object resolveReference(JsonObject jsonObject) throws Exception {
            // Not used in this test.
            return null;
        }

        @Override
        protected void setTarget(JsonObject jsonObject, Object target) {
            // Not used in this test.
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Arrange – create a mock JsonObject that looks like a fresh, not‑finished object
        JsonObject mockRoot = mock(JsonObject.class);
        // The object is not a reference and not finished yet
        when(mockRoot.isReference()).thenReturn(false);
        when(mockRoot.isFinished()).thenReturn(false);
        // No target has been created yet
        when(mockRoot.getTarget()).thenReturn(null);
        // No type hint has been set yet
        when(mockRoot.getType()).thenReturn(null);

        // Create a spy of a concrete Resolver implementation so we can stub the protected methods.
        Resolver resolver = spy(new ConcreteResolver());

        // Dummy instance that will be returned from the stubbed methods
        Object dummyInstance = new Object();

        // Stub the protected createInstance(JsonObject) to return our dummy instance
        doReturn(dummyInstance).when(resolver).createInstance(any(JsonObject.class));
        // Stub the protected traverseJsonObject(JsonObject) to also return the dummy instance
        doReturn(dummyInstance).when(resolver).traverseJsonObject(any(JsonObject.class));

        // Act – invoke the method under test with a concrete Type (String.class in this case)
        Type rootType = String.class;
        Object result = resolver.toJavaObjects(mockRoot, rootType);

        // Assert – the result should be the dummy instance we stubbed
        assertSame("Resolver should return the instance produced by traverseJsonObject",
                dummyInstance, result);

        // Verify that the JsonObject had its type hint set to the raw class of the supplied Type
        verify(mockRoot).setType(rootType);

        // Verify that createInstance was called exactly once (because getTarget() was null)
        verify(resolver, times(1)).createInstance(mockRoot);
        // Verify that traverseJsonObject was called exactly once
        verify(resolver, times(1)).traverseJsonObject(mockRoot);
    }
}
