package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JsonValue_getId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }

        @Override
        public void clear() {
            // No‑op for test
        }

        @Override
        public int getCol() {
            return 0;
        }

        @Override
        public int getLine() {
            return 0;
        }

        @Override
        public Class<?> getRawType() {
            return null;
        }

        @Override
        public String getRawTypeName() {
            return null;
        }

        @Override
        public Long getReferenceId() {
            return null;
        }

        @Override
        public Object getTarget() {
            return null;
        }

        @Override
        public java.lang.reflect.Type getType() {
            return null;
        }

        @Override
        public boolean hasId() {
            return id != -1L;
        }

        @Override
        public boolean isFinished() {
            return isFinished;
        }

        @Override
        public boolean isReference() {
            return refId != null;
        }

        @Override
        public void setFinished() {
            this.isFinished = true;
        }

        @Override
        public Object setFinishedTarget(Object o, boolean isFinished) {
            this.target = o;
            this.isFinished = isFinished;
            return o;
        }

        @Override
        public void setId(long id) {
            this.id = id;
        }

        @Override
        public void setReferenceId(Long id) {
            this.refId = id;
        }

        @Override
        public Object setTarget(Object target) {
            this.target = target;
            return target;
        }

        @Override
        public void setType(java.lang.reflect.Type type) {
            this.type = type;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the GC in long test suites.
        jsonValue = null;
    }

    @Test
    @DisplayName("getId() returns default value when no id has been set")
    void testGetIdReturnsDefault() {
        // GIVEN: a newly constructed JsonValue (id initialized to -1L by the class)
        // WHEN: we call getId()
        long actual = jsonValue.getId();
        // THEN: the default id should be -1L
        assertEquals(-1L, actual, "Default id should be -1L");
    }

    @Test
    @DisplayName("getId() returns the value previously set via setId(long)")
    void testGetIdAfterSet() {
        // GIVEN: a JsonValue with a specific id set
        long expectedId = 42L;
        jsonValue.setId(expectedId);
        // WHEN: we retrieve the id
        long actual = jsonValue.getId();
        // THEN: the retrieved id matches the one we set
        assertEquals(expectedId, actual, "Id returned by getId() should match the value set by setId()");
    }

    @ParameterizedTest(name = "setId({0}) => getId() returns {1}")
    @CsvSource({ "0,0", "123456789,123456789", "-42,-42", "9876543210,9876543210" })
    @DisplayName("getId() returns the value previously set via setId(long) for various inputs")
    void testGetIdAfterSetParameterized(long setId, long expected) {
        // GIVEN: a JsonValue with a specific id set
        jsonValue.setId(setId);
        // WHEN: we retrieve the id
        long actual = jsonValue.getId();
        // THEN: the retrieved id matches the one we set
        assertEquals(expected, actual, () -> "Id returned by getId() should match the value set by setId(" + setId + ")");
    }

    @Test
    @DisplayName("setReferenceId does not modify the id field")
    void testSetReferenceIdDoesNotChangeId() {
        // GIVEN: a fresh JsonValue instance
        // WHEN: we set a reference id
        jsonValue.setReferenceId(100L);
        // THEN: the id field should remain at its default value (-1)
        assertEquals(-1L, jsonValue.getId(), "Calling setReferenceId should not affect the id field");
    }
}
