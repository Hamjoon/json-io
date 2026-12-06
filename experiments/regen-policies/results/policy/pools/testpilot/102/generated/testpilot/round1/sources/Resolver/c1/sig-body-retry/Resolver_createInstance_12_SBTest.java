package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createInstance(JsonObject)}.
 * This test verifies the short‑circuit behavior when the {@link JsonObject}
 * already contains a target instance.
 */
public class Resolver_createInstance_12_SBTest {

    @Test
    public void testCreateInstance() {
        // Arrange: mock a JsonObject that already has a target instance.
        Object expectedTarget = new Object();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // Act: invoke the method under test.
        // Resolver is abstract, so we create a mock that calls real methods.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Object actual = resolver.createInstance(jsonObj);

        // Assert: the resolver should return the existing target without further processing.
        assertSame("Resolver should return the pre‑existing target object", expectedTarget, actual);
        // Verify that no other interactions (e.g., setTarget) were performed.
        Mockito.verify(jsonObj, Mockito.never()).setTarget(Mockito.any());
        Mockito.verify(jsonObj, Mockito.never()).setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
    }
}
