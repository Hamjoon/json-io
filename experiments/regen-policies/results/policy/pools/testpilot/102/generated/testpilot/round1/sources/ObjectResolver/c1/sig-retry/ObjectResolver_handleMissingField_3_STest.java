package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;

/**
 * Tests for the protected {@code handleMissingField} method of {@link ObjectResolver}.
 * The test creates a concrete subclass that exposes the method, supplies a
 * {@link JsonObject} containing a field that does not exist on the target object,
 * and verifies that the method executes without throwing and leaves the JSON
 * unchanged.
 */
public class ObjectResolver_handleMissingField_3_STest {

    /** Simple POJO with no fields – used as the target object for the test. */
    public static class EmptyBean {
        // intentionally empty
    }

    /**
     * Concrete subclass of {@link ObjectResolver} that makes the protected
     * {@code handleMissingField} method publicly accessible for testing.
     */
    private static class TestResolver extends ObjectResolver {
        public TestResolver() {
            // ObjectResolver requires three arguments: ReadOptions, ReferenceTracker, and Converter.
            // The default constructors of these classes are sufficient for this test.
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        public void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            // call the protected method in the superclass
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange ------------------------------------------------------------
        // Create a JsonObject that contains a field not present on the target bean.
        JsonObject json = new JsonObject();
        json.put("unknownField", "someValue");

        // Target object that has no such field.
        EmptyBean bean = new EmptyBean();

        // Resolver instance that exposes the protected method.
        TestResolver resolver = new TestResolver();

        // Act ----------------------------------------------------------------
        // The method should complete without throwing any exception.
        resolver.invokeHandleMissingField(json, bean, "unknownField");

        // Assert ---------------------------------------------------------------
        // The JsonObject should still contain the original entry (the method does
        // not remove or modify unknown fields).
        assertTrue("JsonObject should still contain the unknown field after handling",
                json.containsKey("unknownField"));
        assertEquals("The value of the unknown field must remain unchanged",
                "someValue", json.get("unknownField"));
    }
}
