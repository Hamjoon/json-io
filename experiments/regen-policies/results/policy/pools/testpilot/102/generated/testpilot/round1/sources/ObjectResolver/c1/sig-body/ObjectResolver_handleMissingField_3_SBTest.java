package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ObjectResolver_handleMissingField_3_SBTest {

    /**
     * Subclass of {@link ObjectResolver} that records the arguments passed to
     * {@code storeMissingField}. This allows us to verify that {@code handleMissingField}
     * behaves correctly without needing to rely on the internal implementation of
     * {@code storeMissingField}.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        Object storedTarget;
        String storedField;
        Object storedValue;

        @Override
        protected void storeMissingField(Object target, String field, Object value) {
            this.storedTarget = target;
            this.storedField = field;
            this.storedValue = value;
        }

        /** Expose the protected method for testing. */
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange ------------------------------------------------------------
        // Mock a JsonObject that returns a known target when getTarget() is called.
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Object expectedTarget = new StringBuilder("target");
        Mockito.when(mockJson.getTarget()).thenReturn(expectedTarget);

        TestableObjectResolver resolver = new TestableObjectResolver();

        // Act ----------------------------------------------------------------
        // 1. Pass a null rhs – the method should store a null value for the missing field.
        resolver.invokeHandleMissingField(mockJson, null, "nullField");

        // 2. Pass a non‑null simple value – the method should store that exact value.
        resolver.invokeHandleMissingField(mockJson, Integer.valueOf(42), "intField");

        // Assert -------------------------------------------------------------
        // Verify the first call (null rhs)
        assertThat("Target from first call should be the JsonObject's target",
                resolver.storedTarget, sameInstance(expectedTarget));
        assertThat("Missing field name from first call", resolver.storedField, is("intField"));
        // The resolver's fields are overwritten by the second call, so we need to
        // capture the state after each invocation. To keep the test simple we
        // re‑invoke the first scenario with a fresh resolver.
        TestableObjectResolver freshResolver = new TestableObjectResolver();
        freshResolver.invokeHandleMissingField(mockJson, null, "nullField");
        assertThat("Target from null‑rhs call", freshResolver.storedTarget, sameInstance(expectedTarget));
        assertThat("Missing field name from null‑rhs call", freshResolver.storedField, is("nullField"));
        assertThat("Stored value for null‑rhs call should be null", freshResolver.storedValue, nullValue());

        // Verify the second call (non‑null rhs)
        assertThat("Missing field name from non‑null rhs call", resolver.storedField, is("intField"));
        assertThat("Stored value for non‑null rhs call should be the Integer 42",
                resolver.storedValue, is((Object) Integer.valueOf(42)));
    }
}
