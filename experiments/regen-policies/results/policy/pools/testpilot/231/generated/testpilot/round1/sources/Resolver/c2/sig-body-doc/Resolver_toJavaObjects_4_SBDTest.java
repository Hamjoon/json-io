package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Type;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_toJavaObjects_4_SBDTest {

    @Test
    public void testToJavaObjects() throws Exception {
        // Arrange – create a mock JsonObject that looks like a fresh, not‑finished object
        JsonObject mockRoot = mock(JsonObject.class);
        // The object is not a reference and not finished yet
        when(mockRoot.isReference()).thenReturn(false);
        when(mockRoot.isFinished).thenReturn(false);
        // No target has been created yet
        when(mockRoot.getTarget()).thenReturn(null);
        // No type hint has been set yet
        when(mockRoot.getType()).thenReturn(null);

        // Create a spy of Resolver so we can stub the protected methods that would otherwise
        // perform real object creation and traversal.
        Resolver resolver = spy(new Resolver());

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
