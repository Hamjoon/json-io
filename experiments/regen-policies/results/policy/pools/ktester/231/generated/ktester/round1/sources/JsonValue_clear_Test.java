package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonValue_clear_Test {

    /**
     * Instance of a concrete JsonValue used for testing.
     */
    private JsonValue jsonValue;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of the abstract JsonValue.
        jsonValue = new JsonValue() {

            @Override
            public boolean isArray() {
                return false;
            }
        };
        // Initialise the fields that clear() is expected to reset.
        jsonValue.setId(42L);
        jsonValue.setReferenceId(99L);
        jsonValue.setType(String.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference for safety; not strictly required.
        jsonValue = null;
    }

    @Test
    void clear_resetsIdTypeAndReferenceId() {
        // Preconditions – ensure the fields have the values we set in @BeforeEach.
        assertEquals(42L, jsonValue.getId(), "Pre‑condition: id should be set");
        assertEquals(String.class, jsonValue.getRawType(), "Pre‑condition: type should be set");
        assertEquals(99L, jsonValue.getReferenceId(), "Pre‑condition: reference id should be set");
        // Invoke the method under test.
        jsonValue.clear();
        // Verify that clear() has reset the expected fields.
        assertEquals(-1L, jsonValue.getId(), "clear() should reset id to -1");
        assertNull(jsonValue.getType(), "clear() should reset type to null");
        assertNull(jsonValue.getReferenceId(), "clear() should reset reference id to null");
    }

    @Test
    void clear_onFreshInstanceLeavesDefaultsUnchanged() {
        // Create a fresh instance with default values (no explicit setup).
        JsonValue fresh = new JsonValue() {

            @Override
            public boolean isArray() {
                return false;
            }
        };
        // Verify defaults before clear.
        assertEquals(-1L, fresh.getId(), "Default id should be -1");
        assertNull(fresh.getType(), "Default type should be null");
        assertNull(fresh.getReferenceId(), "Default reference id should be null");
        // Clear should keep defaults unchanged.
        fresh.clear();
        assertEquals(-1L, fresh.getId(), "After clear, id should remain -1");
        assertNull(fresh.getType(), "After clear, type should remain null");
        assertNull(fresh.getReferenceId(), "After clear, reference id should remain null");
    }

    @Test
    void clear_resetsOnlyIdTypeAndRefId_othersStayIntact() throws Exception {
        // Set additional fields via reflection / public API.
        jsonValue.setTarget(new Object());
        // sets isFinished = true
        jsonValue.setFinished();
        // line and col are protected – use reflection.
        Field lineField = JsonValue.class.getDeclaredField("line");
        Field colField = JsonValue.class.getDeclaredField("col");
        lineField.setAccessible(true);
        colField.setAccessible(true);
        lineField.setInt(jsonValue, 10);
        colField.setInt(jsonValue, 20);
        // Verify pre‑conditions.
        assertEquals(10, jsonValue.getLine());
        assertEquals(20, jsonValue.getCol());
        assertNotNull(jsonValue.getTarget());
        assertTrue(jsonValue.isFinished());
        // Clear should only affect id, type, refId.
        jsonValue.clear();
        // id, type, refId are reset.
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getType());
        assertNull(jsonValue.getReferenceId());
        // Other fields remain unchanged.
        assertEquals(10, jsonValue.getLine(), "line should stay unchanged");
        assertEquals(20, jsonValue.getCol(), "col should stay unchanged");
        assertNotNull(jsonValue.getTarget(), "target should stay unchanged");
        assertTrue(jsonValue.isFinished(), "isFinished should stay unchanged");
    }

    @Test
    void clear_resetsIdFromLongMaxValue_andHasIdBecomesFalse() {
        jsonValue.setId(Long.MAX_VALUE);
        assertTrue(jsonValue.hasId(), "hasId() should be true before clear");
        jsonValue.clear();
        assertEquals(-1L, jsonValue.getId(), "id should be reset to -1");
        assertFalse(jsonValue.hasId(), "hasId() should be false after clear");
    }

    @Test
    void clear_resetsIdFromNegativeValue_otherThanMinusOne() {
        jsonValue.setId(-42L);
        jsonValue.clear();
        assertEquals(-1L, jsonValue.getId(), "id should be reset to -1 even if it was a different negative value");
    }

    @Test
    void clear_resetsReferenceId_andIsReferenceBecomesFalse() {
        jsonValue.setReferenceId(123L);
        assertTrue(jsonValue.isReference(), "isReference() should be true before clear");
        jsonValue.clear();
        assertNull(jsonValue.getReferenceId(), "reference id should be null after clear");
        assertFalse(jsonValue.isReference(), "isReference() should be false after clear");
    }

    @Test
    void clear_whenReferenceIdAlreadyNull_noExceptionAndRemainsNull() {
        // explicitly null
        jsonValue.setReferenceId(null);
        assertNull(jsonValue.getReferenceId());
        // Should not throw.
        assertDoesNotThrow(() -> jsonValue.clear());
        assertNull(jsonValue.getReferenceId(), "reference id should stay null");
    }

    @Test
    void clear_resetsComplexParameterizedType() {
        // Create a ParameterizedType representing List<String>.
        ParameterizedType listStringType = new ParameterizedType() {

            @Override
            public Type[] getActualTypeArguments() {
                return new Type[] { String.class };
            }

            @Override
            public Type getRawType() {
                return List.class;
            }

            @Override
            public Type getOwnerType() {
                return null;
            }
        };
        jsonValue.setType(listStringType);
        assertEquals(List.class, jsonValue.getRawType(), "Raw type should be List before clear");
        jsonValue.clear();
        assertNull(jsonValue.getType(), "type should be null after clear");
        assertNull(jsonValue.getRawType(), "raw type should be null after clear");
    }

    @Test
    void clear_resetsPrimitiveType() {
        jsonValue.setType(int.class);
        assertEquals(int.class, jsonValue.getRawType(), "Raw type should be int before clear");
        jsonValue.clear();
        assertNull(jsonValue.getType(), "type should be null after clear");
        assertNull(jsonValue.getRawType(), "raw type should be null after clear");
    }

    @Test
    void clear_multipleInvocationsMaintainResetState() {
        jsonValue.setId(7L);
        jsonValue.setReferenceId(8L);
        jsonValue.setType(Double.class);
        // First clear.
        jsonValue.clear();
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getReferenceId());
        assertNull(jsonValue.getType());
        // Second clear – should stay the same.
        jsonValue.clear();
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getReferenceId());
        assertNull(jsonValue.getType());
        // Third clear – still unchanged.
        jsonValue.clear();
        assertEquals(-1L, jsonValue.getId());
        assertNull(jsonValue.getReferenceId());
        assertNull(jsonValue.getType());
    }

    @Test
    void clear_multipleTimesDoesNotAffectOtherFields() throws Exception {
        // Set other fields.
        jsonValue.setTarget(new Object());
        jsonValue.setFinished();
        Field lineField = JsonValue.class.getDeclaredField("line");
        Field colField = JsonValue.class.getDeclaredField("col");
        lineField.setAccessible(true);
        colField.setAccessible(true);
        lineField.setInt(jsonValue, 10);
        colField.setInt(jsonValue, 20);
        // First clear.
        jsonValue.clear();
        // Second clear.
        jsonValue.clear();
        // Verify that non‑reset fields are unchanged.
        assertEquals(10, jsonValue.getLine());
        assertEquals(20, jsonValue.getCol());
        assertNotNull(jsonValue.getTarget());
        assertTrue(jsonValue.isFinished());
    }

    @Test
    void getRawTypeName_returnsNullAfterClear() {
        jsonValue.setType(java.util.Date.class);
        assertEquals("java.util.Date", jsonValue.getRawTypeName(), "Raw type name should be populated before clear");
        jsonValue.clear();
        assertNull(jsonValue.getRawTypeName(), "Raw type name should be null after clear");
    }

    @Test
    void gettersAfterClearReflectResetValues() {
        jsonValue.setId(555L);
        jsonValue.setReferenceId(777L);
        jsonValue.setType(Long.class);
        // Verify getters before clear.
        assertEquals(555L, jsonValue.getId());
        assertEquals(777L, jsonValue.getReferenceId());
        jsonValue.clear();
        // Verify after clear.
        assertEquals(-1L, jsonValue.getId(), "id should be -1 after clear");
        assertNull(jsonValue.getReferenceId(), "reference id should be null after clear");
        assertNull(jsonValue.getType(), "type should be null after clear");
    }
}