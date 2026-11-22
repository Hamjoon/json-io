package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonValue_getReferenceId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up per‑test resources if any (none needed here).
        jsonValue = null;
    }

    @Test
    @DisplayName("getReferenceId() returns null when no reference id has been set")
    void testGetReferenceId_DefaultIsNull() {
        // Given: a fresh JsonValue instance with no reference id set
        // When: retrieving the reference id
        Long refId = jsonValue.getReferenceId();
        // Then: the result should be null
        assertNull(refId, "Reference id should be null by default");
    }

    @Test
    @DisplayName("setReferenceId(Long) stores the value and getReferenceId() returns it")
    void testSetAndGetReferenceId() {
        // Given: a JsonValue instance and an expected reference id
        Long expected = 123L;
        // When: setting a reference id
        jsonValue.setReferenceId(expected);
        // Then: getReferenceId() should return the same value
        assertEquals(expected, jsonValue.getReferenceId(), "Reference id returned should match the value that was set");
    }

    @Test
    @DisplayName("setReferenceId(null) clears the reference id")
    void testSetReferenceIdToNullClearsValue() {
        // Given: a JsonValue with a previously set reference id
        jsonValue.setReferenceId(99L);
        assertNotNull(jsonValue.getReferenceId(), "Pre‑condition: reference id should be set");
        // When: clearing the reference id
        jsonValue.setReferenceId(null);
        // Then: getReferenceId() returns null
        assertNull(jsonValue.getReferenceId(), "Reference id should be null after being cleared with setReferenceId(null)");
    }
}
