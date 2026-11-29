package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Resolver#createInstanceUsingClassFactory(Class, JsonObject)}.
 */
public class Resolver_createInstanceUsingClassFactory_13_STest {

    /**
     * Simple POJO that provides a static factory method named {@code classFactory}
     * which the {@link Resolver} should invoke when creating an instance via a
     * class‑factory.
     */
    public static class TestClass {
        public final String value;

        private TestClass(String value) {
            this.value = value;
        }

        /**
         * The convention used by json‑io is a static method called {@code classFactory}
         * that receives a {@link JsonObject} and returns an instance of the target class.
         */
        public static TestClass classFactory(JsonObject json) {
            // The JSON representation is expected to contain a field named "value".
            Object v = json.get("value");
            return new TestClass(v == null ? null : v.toString());
        }
    }

    @Test
    public void testCreateInstanceUsingClassFactory() {
        // Arrange – build a JsonObject that mimics the JSON representation of TestClass.
        JsonObject json = new JsonObject();
        json.put("value", "hello world");

        // Act – ask the Resolver to create an instance using the class‑factory mechanism.
        Resolver resolver = new Resolver(); // Resolver instance required because the method is non‑static
        Object result = resolver.createInstanceUsingClassFactory(TestClass.class, json);

        // Assert – the result should be a non‑null TestClass with the expected field value.
        assertNotNull("Resolver should have returned a non‑null instance", result);
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass tc = (TestClass) result;
        assertEquals("The factory should have populated the 'value' field from JSON",
                     "hello world", tc.value);
    }
}
