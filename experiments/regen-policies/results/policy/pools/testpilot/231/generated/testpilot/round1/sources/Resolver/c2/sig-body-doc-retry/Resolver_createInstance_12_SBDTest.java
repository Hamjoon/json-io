package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_createInstance_12_SBDTest {

    @Test
    public void testCreateInstance() {
        // Arrange: create a mock JsonObject that already has a target instance set
        JsonObject mockJson = mock(JsonObject.class);
        Object existingTarget = new Object();

        // getTarget() returns the existing instance, causing Resolver to short‑circuit
        when(mockJson.getTarget()).thenReturn(existingTarget);

        // The other methods should not be invoked, but we provide default stubs
        when(mockJson.getItems()).thenReturn(null);
        when(mockJson.hasValue()).thenReturn(false);
        when(mockJson.isEmpty()).thenReturn(true);

        // Resolver is abstract, so we create a mock that calls real methods where possible
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Act: invoke the method under test
        Object result = resolver.createInstance(mockJson);

        // Assert: the returned object is the same instance that was already set
        assertSame("Resolver should return the pre‑existing target object", existingTarget, result);

        // Verify that no further mutation methods were called on the JsonObject
        verify(mockJson, never()).setTarget(any());
        verify(mockJson, never()).setFinishedTarget(any(), anyBoolean());
        verify(mockJson, never()).setTarget(any(Object.class));
    }
}
