package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstanceUsingClassFactory_12_STest {

    /**
     * Verify that {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)} correctly
     * discovers and invokes a static factory method named {@code createInstance} that accepts a
     * {@link JsonObject} and returns an instance of the target class.
     */
    @Test
    public void testCreateInstanceUsingClassFactory() {
        // Arrange – a JsonObject (empty is fine for this test) and a Resolver instance.
        JsonObject json = new JsonObject();

        // Resolver is abstract; instantiate an anonymous concrete subclass for testing.
        Resolver resolver = new Resolver() {};

        // Act – ask the resolver to create an instance of the test class via its factory method.
        Object result = resolver.createInstanceUsingClassFactory(TestClass.class, json);

        // Assert – the factory method should have been called and returned a non‑null instance.
        assertNotNull("Resolver should return a non‑null instance", result);
        assertTrue("Returned object should be of type TestClass", result instanceof TestClass);
        assertTrue("Factory method should have been invoked", TestClass.factoryInvoked);
    }

    /**
     * Simple POJO that provides a static factory method matching the convention used by
     * {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
     */
    public static class TestClass {
        // Flag used by the test to confirm that the factory method was executed.
        static boolean factoryInvoked = false;

        // Private constructor to ensure instances can only be created via the factory.
        private TestClass() { }

        /**
         * Factory method expected by Resolver. The name and signature are important:
         *   - static
         *   - returns an instance of the declaring class
         *   - accepts a single JsonObject argument
         */
        public static TestClass createInstance(JsonObject json) {
            factoryInvoked = true;          // record that we were called
            // In a real scenario we could use data from the JsonObject; here we ignore it.
            return new TestClass();
        }
    }
}
