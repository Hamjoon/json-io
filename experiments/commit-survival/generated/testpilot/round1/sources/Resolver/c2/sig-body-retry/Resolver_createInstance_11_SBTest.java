package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the early‑exit path of {@link Resolver#createInstance(JsonObject)} when the
 * {@link JsonObject} already contains a target instance.
 */
public class Resolver_createInstance_11_SBTest {

    @Test
    public void testCreateInstance() {
        // Arrange: a Resolver (real‑method mock) and a JsonObject that already has a target instance.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Object expectedTarget = new Object();

        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // Act: invoke the method under test.
        Object actual = resolver.createInstance(jsonObj);

        // Assert: the method should return the pre‑existing target without further processing.
        assertSame("Resolver should return the existing target object", expectedTarget, actual);
    }
}
