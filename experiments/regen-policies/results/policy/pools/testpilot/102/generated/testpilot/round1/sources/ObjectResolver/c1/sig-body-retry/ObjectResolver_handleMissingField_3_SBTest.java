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

        /** Construct the resolver with mocked collaborators required by the super‑constructor. */
        TestableObjectResolver() {
            super(Mockito.mock(ReadOptions.class),
                  Mockito.mock(ReferenceTracker.class),
                  Mockito.mock(Converter.class));
        }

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
    public void testHandleMissingField_withNullRhs() {
        // Arrange
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Object expectedTarget = new StringBuilder("target");
        Mockito.when(mockJson.getTarget()).thenReturn(expectedTarget);

        TestableObjectResolver resolver = new TestableObjectResolver();

        // Act
        resolver.invokeHandleMissingField(mockJson, null, "nullField");

        // Assert
        assertThat("Target should be the JsonObject's target",
                resolver.storedTarget, sameInstance(expectedTarget));
        assertThat("Missing field name should be 'nullField'",
                resolver.storedField, is("nullField"));
        assertThat("Stored value for null‑rhs call should be null",
                resolver.storedValue, nullValue());
    }

    @Test
    public void testHandleMissingField_withNonNullRhs() {
        // Arrange
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Object expectedTarget = new StringBuilder("target");
        Mockito.when(mockJson.getTarget()).thenReturn(expectedTarget);

        TestableObjectResolver resolver = new TestableObjectResolver();

        // Act
        resolver.invokeHandleMissingField(mockJson, Integer.valueOf(42), "intField");

        // Assert
        assertThat("Target should be the JsonObject's target",
                resolver.storedTarget, sameInstance(expectedTarget));
        assertThat("Missing field name should be 'intField'",
                resolver.storedField, is("intField"));
        assertThat("Stored value should be the Integer 42",
                resolver.storedValue, is((Object) Integer.valueOf(42)));
    }
}
