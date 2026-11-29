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
        // Arrange: a JsonObject that already has a target instance
        Object expectedTarget = new Object();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // Act: invoke the method under test
        Resolver resolver = new Resolver(); // uses the default constructor
        Object actual = resolver.createInstance(jsonObj);

        // Assert: the returned object is exactly the pre‑existing target
        assertSame("Resolver should return the existing target without further processing",
                expectedTarget, actual);

        // Verify that getTarget() was the only interaction needed for this path
        Mockito.verify(jsonObj, Mockito.times(1)).getTarget();
        Mockito.verifyNoMoreInteractions(jsonObj);
    }
}
