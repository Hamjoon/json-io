package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ObjectResolver#handleMissingField(JsonObject, Object, String)}.
 */
public class ObjectResolver_handleMissingField_3_SBDTest {

    /**
     * Verify that when the RHS is a {@link JsonObject} that carries a {@code @type}
     * attribute, {@code handleMissingField} creates a Java instance via {@code createInstance}
     * and stores it via {@code storeMissingField}.
     */
    @Test
    public void testHandleMissingField() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Target object that will receive the missing field.
        final Object target = new Object();

        // Mock the JsonObject that represents the container (the object being deserialized).
        JsonObject container = Mockito.mock(JsonObject.class);
        Mockito.when(container.getTarget()).thenReturn(target);

        // Mock the RHS JsonObject that has a @type attribute.
        JsonObject rhs = Mockito.mock(JsonObject.class);
        // No reference id.
        Mockito.when(rhs.getReferenceId()).thenReturn(null);
        // Simulate a @type attribute – any fully‑qualified class name works.
        Mockito.when(rhs.getType()).thenReturn("java.lang.String");
        // Raw type used by the resolver to decide reference‑ability.
        Mockito.when(rhs.getRawType()).thenReturn(String.class);
        // The object is not yet finished (so push would be called in a real resolver).
        Mockito.when(rhs.isFinished).thenReturn(false);

        // Create a test resolver that overrides the protected hooks we need to observe.
        TestResolver resolver = new TestResolver();

        // ----- Act -----------------------------------------------------------
        resolver.callHandleMissingField(container, rhs, "missingField");

        // ----- Assert --------------------------------------------------------
        // The resolver should have stored the missing field with the instance
        // returned from createInstance (a dummy String in this test).
        assertSame("Target object should be the one from the container", target, resolver.storedTarget);
        assertEquals("Field name should be passed through unchanged", "missingField", resolver.storedField);
        assertEquals("Stored value should be the instance created by createInstance",
                TestResolver.CREATED_INSTANCE, resolver.storedValue);
    }

    /**
     * A concrete subclass of {@link ObjectResolver} that exposes the protected
     * {@code handleMissingField} method and records calls to the protected hooks.
     */
    private static class TestResolver extends ObjectResolver {
        // Constants used for verification.
        static final String CREATED_INSTANCE = "created-instance";

        // Captured arguments from storeMissingField.
        Object storedTarget;
        String storedField;
        Object storedValue;

        // Expose the protected method for the test.
        void callHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            // The method we are testing is protected; we can call it directly.
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        // -----------------------------------------------------------------
        // Overridden hooks – they replace the real implementation with test‑friendly behaviour.
        // -----------------------------------------------------------------

        @Override
        protected void storeMissingField(Object target, String missingField, Object value) {
            // Record the parameters for later assertions.
            this.storedTarget = target;
            this.storedField = missingField;
            this.storedValue = value;
        }

        @Override
        protected Object readWithFactoryIfExists(Object rhs, Injector injector) {
            // For this test we do not want any factory handling.
            return null;
        }

        @Override
        protected References getReferences() {
            // Return a dummy References object – it will never be used because
            // our RHS has no reference id.
            return new References() {
                @Override
                public JsonObject getOrThrow(Long id) {
                    fail("getOrThrow should not be called for this test");
                    return null;
                }
            };
        }

        @Override
        protected ReadOptions getReadOptions() {
            // Return a stub that says every class is referenceable.
            return new ReadOptions() {
                @Override
                public boolean isNonReferenceableClass(Class<?> cls) {
                    return false;
                }
            };
        }

        @Override
        protected void push(JsonObject jsonObj) {
            // No‑op for the test – we only need to ensure it does not throw.
        }

        @Override
        protected Object createInstance(JsonObject jObj) {
            // Verify that the JsonObject passed in is the same RHS we mocked.
            assertSame("createInstance should receive the RHS JsonObject", rhs, jObj);
            // Return a dummy instance that we can later verify.
            return CREATED_INSTANCE;
        }
    }

    // Minimal stub interfaces/classes required for compilation.
    // In the real library these are fully‑fledged types; here we only need the methods used above.

    private interface References {
        JsonObject getOrThrow(Long id);
    }

    private interface ReadOptions {
        boolean isNonReferenceableClass(Class<?> cls);
    }
}
