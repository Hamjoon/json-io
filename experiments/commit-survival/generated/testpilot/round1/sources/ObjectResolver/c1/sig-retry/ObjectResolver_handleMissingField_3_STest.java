package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code ObjectResolver#handleMissingField(JsonObject, Object, String)} method.
 */
public class ObjectResolver_handleMissingField_3_STest {

    /**
     * Simple POJO used for the test.
     */
    public static class SimpleBean {
        public String name;
    }

    /**
     * Subclass of {@link ObjectResolver} that exposes the protected {@code handleMissingField}
     * method for testing purposes.
     */
    private static class TestableResolver extends ObjectResolver {
        TestableResolver() {
            // ObjectResolver requires three constructor arguments: ReadOptions, ReferenceTracker, and Converter.
            // We provide Mockito mocks for each of them.
            super(Mockito.mock(ReadOptions.class),
                  Mockito.mock(ReferenceTracker.class),
                  Mockito.mock(Converter.class));
        }

        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            // call the protected method in the superclass
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange ------------------------------------------------------------
        // Create a JsonObject that does NOT contain the field "name"
        JsonObject json = new JsonObject(); // empty JSON representation

        // Create a bean instance with a pre‑populated value for the field that will be "missing"
        SimpleBean bean = new SimpleBean();
        bean.name = "originalValue";

        // Create the resolver we will test
        TestableResolver resolver = new TestableResolver();

        // Act ----------------------------------------------------------------
        // Invoke the method under test. It should *not* modify the existing value
        // of the bean's field because the JSON does not contain that field.
        resolver.invokeHandleMissingField(json, bean, "name");

        // Assert -------------------------------------------------------------
        // The bean's field must remain unchanged.
        assertEquals("originalValue", bean.name);
    }
}
