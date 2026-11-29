package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code handleMissingField} method of {@link ObjectResolver}.
 * The test accesses the method via a subclass that exposes it as a public method.
 */
public class ObjectResolver_handleMissingField_3_STest {

    @Test
    public void testHandleMissingField() throws Exception {
        // Arrange: create a resolver that can call the protected method,
        // a mocked JsonObject (its contents are irrelevant for this test),
        // and a simple POJO with a known field.
        TestableObjectResolver resolver = new TestableObjectResolver();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        DummyPojo dummy = new DummyPojo();

        // Act: invoke the method with a field name that does NOT exist on the POJO.
        resolver.callHandleMissingField(jsonObj, dummy, "nonExistentField");

        // Assert: the existing field on the POJO must remain unchanged.
        assertEquals("initial", dummy.existingField);

        // Act again: invoke the method with a field name that DOES exist on the POJO.
        resolver.callHandleMissingField(jsonObj, dummy, "existingField");

        // Assert: the method should not alter the field's value (no side‑effects expected).
        assertEquals("initial", dummy.existingField);
    }

    /**
     * Subclass that makes the protected {@code handleMissingField} method visible for testing.
     * It supplies the required constructor arguments to {@link ObjectResolver}.
     */
    static class TestableObjectResolver extends ObjectResolver {
        public TestableObjectResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        public void callHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    /**
     * Simple POJO used as the target object for the missing‑field handling.
     */
    static class DummyPojo {
        public String existingField = "initial";
    }
}
