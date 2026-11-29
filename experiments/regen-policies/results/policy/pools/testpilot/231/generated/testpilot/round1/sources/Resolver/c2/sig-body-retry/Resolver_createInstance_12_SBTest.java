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

    /**
     * Minimal concrete implementation of the abstract {@link Resolver}
     * required for the test. All abstract methods are stubbed to return {@code null}
     * because they are not exercised by this particular test case.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) throws ClassNotFoundException {
            return null;
        }

        @Override
        public Class<?> resolveClass(Class<?> clazz) throws ClassNotFoundException {
            return null;
        }

        @Override
        public Class<?> resolveClass(Class<?> clazz, String className) throws ClassNotFoundException {
            return null;
        }
    }

    @Test
    public void testCreateInstance() {
        // Arrange: a concrete Resolver instance and a mocked JsonObject that already has a target.
        Resolver resolver = new TestResolver();
        Object existingTarget = new String("already‑instantiated");

        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(existingTarget);
        // All other JsonObject methods return defaults (null / false) – we don't care about them.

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
