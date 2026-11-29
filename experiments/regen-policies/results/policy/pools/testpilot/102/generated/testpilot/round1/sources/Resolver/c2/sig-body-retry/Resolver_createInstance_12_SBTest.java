package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createInstance(JsonObject)}.
 * This test verifies the short‑circuit behavior when the JsonObject already
 * contains a target instance.
 */
public class Resolver_createInstance_12_SBTest {

    @Test
    public void testCreateInstance() {
        // Arrange: a Resolver mock that calls real methods for concrete implementations.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Object existingTarget = new Object();

        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(existingTarget);

        // Act: invoke the method under test.
        Object result = resolver.createInstance(jsonObj);

        // Assert: the existing target is returned unchanged and no mutating calls are made.
        assertSame("Resolver should return the pre‑existing target object", existingTarget, result);
        Mockito.verify(jsonObj, Mockito.never()).setTarget(Mockito.any());
        Mockito.verify(jsonObj, Mockito.never()).setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
    }
}
