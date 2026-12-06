package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_getReferenceId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass used only for testing the abstract {@code JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // All other abstract or concrete members are inherited unchanged.
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference.
        jsonValue = null;
    }

    private static Stream<Long> boundaryValuesProvider() {
        return Stream.of(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
    }

    @Test
    @DisplayName("getReferenceId() returns null when no reference id has been set")
    void getReferenceId_ReturnsNull_ByDefault() {
        // Given: a newly created JsonValue with no reference id set.
        // When:
        Long ref = jsonValue.getReferenceId();
        // Then:
        assertNull(ref, "Reference id should be null before any call to setReferenceId");
    }

    @Test
    @DisplayName("setReferenceId(Long) stores the value and getReferenceId() returns it")
    void setReferenceId_StoresValue_GetReferenceIdReturnsIt() {
        // Given:
        Long expected = 12345L;
        jsonValue.setReferenceId(expected);
        // When:
        Long actual = jsonValue.getReferenceId();
        // Then:
        assertEquals(expected, actual, "getReferenceId should return the value previously set");
    }

    @Test
    @DisplayName("setReferenceId(null) clears the reference id")
    void setReferenceId_NullClearsValue() {
        // Given: a reference id previously set
        jsonValue.setReferenceId(99L);
        assertNotNull(jsonValue.getReferenceId(), "Pre‑condition failed: reference id should be non‑null");
        // When: we clear it by passing null
        jsonValue.setReferenceId(null);
        // Then:
        assertNull(jsonValue.getReferenceId(), "Reference id should be null after setting it to null");
    }

    @Test
    @DisplayName("Overwrite existing reference ID")
    void overwriteReferenceId() {
        // Set an initial value.
        jsonValue.setReferenceId(1L);
        // Overwrite with a new value.
        jsonValue.setReferenceId(2L);
        // Verify that the second value is the one returned.
        assertEquals(2L, jsonValue.getReferenceId(), "The second setReferenceId should overwrite the first");
    }

    @Test
    @DisplayName("Reference ID object identity (autoboxed Long)")
    void referenceIdObjectIdentity_autoboxed() {
        // autoboxed Long instance
        Long ref = 456L;
        jsonValue.setReferenceId(ref);
        // The same instance must be returned.
        assertSame(ref, jsonValue.getReferenceId(), "getReferenceId should return the exact Long instance stored");
    }

    @Test
    @DisplayName("Reference ID object identity with explicit new Long")
    void referenceIdObjectIdentity_explicitNewLong() {
        // explicit new Long instance
        Long ref = new Long(789L);
        jsonValue.setReferenceId(ref);
        assertSame(ref, jsonValue.getReferenceId(), "getReferenceId should return the same Long object that was set");
    }

    @ParameterizedTest(name = "Boundary value {0}")
    @MethodSource("boundaryValuesProvider")
    @DisplayName("Boundary values for reference ID")
    void boundaryValuesForReferenceId(Long boundaryValue) {
        jsonValue.setReferenceId(boundaryValue);
        assertEquals(boundaryValue, jsonValue.getReferenceId(), "Boundary value should be stored and retrieved unchanged");
    }

    @Test
    @DisplayName("Idempotent getReferenceId calls")
    void idempotentGetReferenceIdCalls() {
        Long expected = 555L;
        jsonValue.setReferenceId(expected);
        // Call getReferenceId multiple times and verify both value and identity.
        for (int i = 0; i < 5; i++) {
            Long actual = jsonValue.getReferenceId();
            assertEquals(expected, actual, "Repeated calls must return the same value");
            assertSame(expected, actual, "Repeated calls must return the same Long instance");
        }
    }

    @Test
    @DisplayName("Reference ID remains unchanged after unrelated state changes")
    void referenceIdUnaffectedByUnrelatedChanges() {
        jsonValue.setReferenceId(42L);
        // Perform unrelated mutations.
        jsonValue.setId(99L);
        jsonValue.setFinished();
        // Verify reference id is still the original value.
        assertEquals(42L, jsonValue.getReferenceId(), "Reference id should stay unchanged after unrelated state modifications");
    }
}
