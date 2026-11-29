package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Answers;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_valueToTarget_14_SBTest {

    @Test
    public void testValueToTarget() {
        // Arrange: a JsonObject whose type is null should cause valueToTarget to return false
        JsonObject json = mock(JsonObject.class);
        when(json.getType()).thenReturn(null);

        // Use a mock of the abstract Resolver that calls real methods
        Resolver resolver = mock(Resolver.class, Answers.CALLS_REAL_METHODS);

        // Act
        boolean result = resolver.valueToTarget(json);

        // Assert
        assertFalse("valueToTarget should return false when JsonObject type is null", result);
        // Verify that no attempt was made to set a finished target on the JsonObject
        verify(json, never()).setFinishedTarget(any(), anyBoolean());
    }
}
