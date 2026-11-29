package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Resolver_createInstance_11_SBDTest {

    @Test
    public void testCreateInstance() {
        // Arrange: a Resolver mock that calls real methods (createInstance is concrete)
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Object expectedTarget = new Object();

        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // Act: invoke the method under test.
        Object actual = resolver.createInstance(jsonObj);

        // Assert: the same target object is returned and no other JsonObject methods are invoked.
        assertSame("Resolver should return the existing target object unchanged", expectedTarget, actual);
        Mockito.verify(jsonObj, Mockito.times(1)).getTarget();
        Mockito.verifyNoMoreInteractions(jsonObj);
    }
}
