package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code Resolver#createInstance(JsonObject)} method.
 * This test verifies the short‑circuit path where the JsonObject already
 * contains a target instance. In that case the resolver must return the
 * existing target without attempting any further instantiation logic.
 */
public class Resolver_createInstance_12_SBTest {

    @Test
    public void testCreateInstance() {
        // Arrange: a Resolver instance and a mocked JsonObject that already has a target.
        Resolver resolver = new Resolver();
        Object existingTarget = new String("already‑instantiated");

        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(existingTarget);
        // All other methods should return defaults (null / false) – we don't care about them.

        // Act: invoke the method under test.
        Object result = resolver.createInstance(jsonObj);

        // Assert: the resolver returns the pre‑existing target.
        assertSame("Resolver should return the existing target object", existingTarget, result);

        // Verify that no further mutation methods were called on the JsonObject.
        Mockito.verify(jsonObj, Mockito.never()).setTarget(Mockito.any());
        Mockito.verify(jsonObj, Mockito.never()).setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
        Mockito.verify(jsonObj, Mockito.never()).setTarget(Mockito.any());
    }
}
