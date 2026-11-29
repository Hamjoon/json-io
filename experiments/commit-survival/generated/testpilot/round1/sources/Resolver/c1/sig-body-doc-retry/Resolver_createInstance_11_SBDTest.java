package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#createInstance(JsonObject)}.
 */
public class Resolver_createInstance_11_SBDTest {

    @Test
    public void testCreateInstance_returnsExistingTarget() {
        // Arrange: a Resolver mock that calls real methods and a JsonObject mock that already has a target.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        String expectedTarget = "alreadyCreated";
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // Act: invoke the method under test.
        Object actual = resolver.createInstance(jsonObj);

        // Assert: the returned object is the same instance that was already present.
        assertSame("Resolver should return the pre‑existing target object", expectedTarget, actual);

        // Verify that Resolver only queried the target and performed no further interactions.
        Mockito.verify(jsonObj).getTarget();
        Mockito.verifyNoMoreInteractions(jsonObj);
    }
}
