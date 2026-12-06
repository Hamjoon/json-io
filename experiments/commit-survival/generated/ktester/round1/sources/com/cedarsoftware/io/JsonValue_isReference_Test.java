package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class JsonValue_isReference_Test {

    private JsonValue jsonValue;

    /**
     * Simple concrete subclass used for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            // Not relevant for the isReference() tests.
            return false;
        }
        // The abstract class already provides concrete implementations for all
        // other methods, so no further overrides are required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in long test suites.
        jsonValue = null;
    }

    @Test
    @DisplayName("isReference() returns false when reference id is null (default state)")
    void isReferenceReturnsFalseWhenRefIdIsNull() {
        // Given: a newly created JsonValue with no reference id set (refId == null)
        // When:
        boolean result = jsonValue.isReference();
        // Then:
        assertFalse(result, "Expected isReference() to be false when refId is null");
    }

    @Test
    @DisplayName("isReference() returns true after setting a non‑null reference id")
    void isReferenceReturnsTrueWhenRefIdIsSet() {
        // Given: a JsonValue with a reference id assigned
        Long expectedRefId = 42L;
        jsonValue.setReferenceId(expectedRefId);
        // When:
        boolean result = jsonValue.isReference();
        // Then:
        assertTrue(result, "Expected isReference() to be true after setting refId");
        assertEquals(expectedRefId, jsonValue.getReferenceId(), "The stored reference id should match the value that was set");
    }

    @Test
    @DisplayName("isReference() reflects changes when reference id is cleared")
    void isReferenceReflectsClearedReferenceId() {
        // Given: a JsonValue with a reference id, then cleared back to null
        jsonValue.setReferenceId(1L);
        assertTrue(jsonValue.isReference(), "Precondition: should be a reference after setting id");
        // When: clear the reference id by setting it to null
        jsonValue.setReferenceId(null);
        // Then:
        assertFalse(jsonValue.isReference(), "Expected isReference() to be false after clearing refId");
        assertNull(jsonValue.getReferenceId(), "Reference id should be null after clearing");
    }

    @Test
    @DisplayName("Changing unrelated fields does not affect reference status")
    void unrelatedFieldsDoNotAffectIsReference() {
        // Given: a JsonValue with various unrelated fields changed
        jsonValue.setId(123L);
        jsonValue.setJavaType(String.class);
        jsonValue.setTarget("someTarget");
        // marks the value as finished
        jsonValue.setFinished();
        // Ensure refId is still null
        assertNull(jsonValue.getReferenceId(), "Precondition: refId must be null");
        // When:
        boolean result = jsonValue.isReference();
        // Then:
        assertFalse(result, "Changing fields unrelated to reference id must not turn isReference() true");
    }

    @Test
    @DisplayName("isReference() returns true when reference id is zero (0L)")
    void isReferenceTrueWhenRefIdIsZero() {
        // Given: a JsonValue with reference id set to zero
        jsonValue.setReferenceId(0L);
        // When:
        boolean result = jsonValue.isReference();
        // Then:
        assertTrue(result, "Zero (0L) is a non‑null Long, so isReference() must be true");
        assertEquals(0L, jsonValue.getReferenceId(), "The stored reference id should be exactly 0L");
    }
}
