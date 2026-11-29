package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_createInstance_12_SBDTest {

    @Test
    public void testCreateInstance() {
        // Arrange: a JsonObject that already has a target instance set
        Object expectedTarget = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // Act: invoke the method under test using a mock that calls real methods
        Resolver resolver = mock(Resolver.class, CALLS_REAL_METHODS);
        Object actual = resolver.createInstance(jsonObj);

        // Assert: the returned object is the pre‑existing target
        assertSame("Resolver should return the existing target from JsonObject", expectedTarget, actual);

        // Verify that Resolver does not attempt to set a new target when one already exists
        verify(jsonObj, never()).setTarget(any());
        verify(jsonObj, never()).setFinishedTarget(any(), anyBoolean());
    }
}
