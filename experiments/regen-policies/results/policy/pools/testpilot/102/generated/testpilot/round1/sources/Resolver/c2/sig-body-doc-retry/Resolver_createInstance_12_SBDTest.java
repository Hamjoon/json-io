package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createInstance(JsonObject)}.
 */
public class Resolver_createInstance_12_SBDTest {

    @Test
    public void testCreateInstance() {
        // Arrange: a Resolver mock that calls real methods and a JsonObject that already has a target set.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Object expectedTarget = new Object();

        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // Act: invoke the method under test.
        Object actual = resolver.createInstance(jsonObj);

        // Assert: the returned object should be the same instance that was already set.
        assertSame("Resolver should return the existing target without further processing", expectedTarget, actual);

        // Verify that only getTarget() was called on the mock (early‑exit path).
        Mockito.verify(jsonObj).getTarget();
        Mockito.verifyNoMoreInteractions(jsonObj);
    }
}
