package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Type;

class JsonValue_clear_Test {

    /**
     * Concrete instance of the abstract {@link JsonValue} used for testing.
     */
    private JsonValue jsonValue;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of JsonValue.
        jsonValue = new JsonValue() {

            @Override
            public boolean isArray() {
                return false;
            }
        };
        // Initialise the fields that {@code clear()} is expected to reset.
        jsonValue.setId(12345L);
        jsonValue.setReferenceId(67890L);
        jsonValue.setType(String.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        jsonValue = null;
    }

    @Test
    @DisplayName("clear() resets id, type and reference id to default values")
    void testClearResetsFields() {
        // ----- pre‑condition checks -------------------------------------------------
        assertEquals(12345L, jsonValue.getId(), "Pre‑condition: id should be set");
        assertEquals(67890L, jsonValue.getReferenceId(), "Pre‑condition: refId should be set");
        assertEquals(String.class, jsonValue.getRawType(), "Pre‑condition: type should be set");
        // ----- method under test ----------------------------------------------------
        jsonValue.clear();
        // ----- verification -----------------------------------------------------------
        assertEquals(-1L, jsonValue.getId(), "id should be reset to -1 after clear()");
        assertNull(jsonValue.getReferenceId(), "refId should be null after clear()");
        assertNull(jsonValue.getType(), "type should be null after clear()");
    }

    @Test
    @DisplayName("clear() can be called repeatedly without side effects")
    void testClearIdempotent() {
        // First clear – puts the object into its default state.
        jsonValue.clear();
        // Capture state after the first clear.
        long idAfterFirst = jsonValue.getId();
        Long refAfterFirst = jsonValue.getReferenceId();
        Type typeAfterFirst = jsonValue.getType();
        // Second clear – should leave the state exactly as it was.
        jsonValue.clear();
        // Verify that nothing changed.
        assertEquals(idAfterFirst, jsonValue.getId(), "id should remain unchanged on second clear()");
        assertEquals(refAfterFirst, jsonValue.getReferenceId(), "refId should remain unchanged on second clear()");
        assertEquals(typeAfterFirst, jsonValue.getType(), "type should remain unchanged on second clear()");
    }
}
