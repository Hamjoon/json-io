package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Resolver_valueToTarget_14_SBTest {

    @Test
    public void testValueToTarget() throws Exception {
        // Arrange: create a Resolver mock that calls real methods (Resolver is abstract)
        Resolver resolver = mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        JsonObject jsonObject = mock(JsonObject.class);
        // Simulate a JsonObject with no type information – the method should return false
        when(jsonObject.getType()).thenReturn(null);

        // Act: invoke the method under test
        boolean result = resolver.valueToTarget(jsonObject);

        // Assert: the method should return false and must not attempt to set a finished target
        assertFalse("valueToTarget should return false when JsonObject type is null", result);
        verify(jsonObject, never()).setFinishedTarget(any(), anyBoolean());
    }
}
