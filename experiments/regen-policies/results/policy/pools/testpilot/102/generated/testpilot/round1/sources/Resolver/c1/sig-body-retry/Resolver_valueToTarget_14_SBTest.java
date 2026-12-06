package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#valueToTarget(JsonObject)}.
 * This test verifies the early‑exit path when the supplied {@link JsonObject}
 * does not contain a type definition (i.e., {@code getType()} returns {@code null}).
 */
public class Resolver_valueToTarget_14_SBTest {

    @Test
    public void testValueToTarget() {
        // Arrange: create a Resolver mock that calls real methods (valueToTarget is concrete)
        // and a JsonObject mock that reports no type.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        JsonObject jsonObject = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObject.getType()).thenReturn(null);

        // Act: invoke the method under test.
        boolean result = resolver.valueToTarget(jsonObject);

        // Assert: the method should return false and must not attempt to set a target.
        assertFalse("valueToTarget should return false when JsonObject.type is null", result);
        Mockito.verify(jsonObject, Mockito.never())
               .setFinishedTarget(Mockito.any(), Mockito.anyBoolean());
    }
}
