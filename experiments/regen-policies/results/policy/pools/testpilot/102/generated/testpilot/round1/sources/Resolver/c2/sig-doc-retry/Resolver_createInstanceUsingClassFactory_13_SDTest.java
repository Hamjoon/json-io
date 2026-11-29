package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Resolver;
import com.cedarsoftware.util.io.JsonObject;
import com.cedarsoftware.util.io.ClassFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code Resolver#createInstanceUsingClassFactory(Class, JsonObject)} method.
 * The test registers a mock {@link ClassFactory} for a dummy class, invokes the method,
 * and verifies that the instance returned is the one created by the factory and that the
 * {@link JsonObject} is marked as finished when the factory reports the object as final.
 */
public class Resolver_createInstanceUsingClassFactory_13_SDTest {

    /** Dummy class used for the test. */
    public static class Dummy {}

    @Test
    public void testCreateInstanceUsingClassFactory() {
        // ----- arrange -------------------------------------------------------
        // Create a JsonObject that will be passed to the resolver.
        JsonObject json = new JsonObject();

        // The instance that the mock ClassFactory will return.
        Dummy expectedInstance = new Dummy();

        // Mock a ClassFactory that creates the expected instance and reports the object as final.
        @SuppressWarnings("unchecked")
        ClassFactory<Dummy> mockFactory = Mockito.mock(ClassFactory.class);
        Mockito.when(mockFactory.create(Mockito.any())).thenReturn(expectedInstance);
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(true);

        // Register the mock factory with the Resolver for the Dummy class.
        Resolver.addClassFactory(Dummy.class, mockFactory);

        try {
            // ----- act ---------------------------------------------------------
            Object actual = Resolver.createInstanceUsingClassFactory(Dummy.class, json);

            // ----- assert ------------------------------------------------------
            // The resolver should return the exact instance produced by the factory.
            assertSame("Resolver should return the instance created by the ClassFactory",
                       expectedInstance, actual);

            // Because the factory reported the object as final, the JsonObject must be marked finished.
            assertTrue("JsonObject should be marked as finished when the factory creates a final object",
                       json.isFinished());
        } finally {
            // ----- cleanup ------------------------------------------------------
            // Remove the mock factory to avoid side‑effects on other tests.
            Resolver.removeClassFactory(Dummy.class);
        }
    }
}
