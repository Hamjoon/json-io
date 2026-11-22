package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JsonValue_getId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete implementation of {@link JsonValue} for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }

        /**
         * {@inheritDoc}
         *  For the purpose of these unit tests we simply reset the fields that
         *  influence {@link JsonValue#getId()}.
         */
        @Override
        public void clear() {
            this.id = -1L;
            this.refId = null;
            this.target = null;
            this.isFinished = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        jsonValue = null;
    }

    @Test
    void defaultIdShouldBeMinusOne() {
        assertEquals(-1L, jsonValue.getId(), "A newly created JsonValue should have an id of -1L (unset).");
    }

    @Test
    void setIdShouldUpdateId() {
        long expectedId = 12345L;
        jsonValue.setId(expectedId);
        assertEquals(expectedId, jsonValue.getId(), "After calling setId, getId should return the newly set value.");
    }

    @Test
    void setIdMultipleTimesShouldReflectLastValue() {
        jsonValue.setId(10L);
        assertEquals(10L, jsonValue.getId(), "First setId call failed.");
        jsonValue.setId(999L);
        assertEquals(999L, jsonValue.getId(), "Second setId call did not overwrite previous value.");
    }

    @Test
    void referenceIdDoesNotAffectId() {
        jsonValue.setReferenceId(42L);
        assertEquals(-1L, jsonValue.getId(), "Setting a reference id should not modify the primary id value.");
    }

    @ParameterizedTest(name = "[{index}] setId({0}) → getId() = {0}")
    @CsvSource({ // positive
    "12345", // zero
    "0", // negative (non‑default)
    "-42" })
    void setIdVariousValuesShouldBeReturned(long idToSet) {
        jsonValue.setId(idToSet);
        assertEquals(idToSet, jsonValue.getId(), "getId() must return the value previously set via setId().");
    }

    @ParameterizedTest(name = "[{index}] setId(Long.MAX_VALUE) → {0}")
    @CsvSource({ // Long.MAX_VALUE
    "9223372036854775807", // Long.MIN_VALUE
    "-9223372036854775808" })
    void boundaryLongValuesShouldBeHandledCorrectly(String idString) {
        long id = Long.parseLong(idString);
        jsonValue.setId(id);
        assertEquals(id, jsonValue.getId(), "Boundary long values must be stored and returned without overflow.");
    }

    @ParameterizedTest(name = "[{index}] setId({0}) then setId({1}) → getId() = {1}")
    @CsvSource({ "111, 555", "0, -999" })
    void multipleSetIdCallsShouldReturnLastValue(long first, long second) {
        jsonValue.setId(first);
        assertEquals(first, jsonValue.getId(), "First setId call did not store the expected value.");
        jsonValue.setId(second);
        assertEquals(second, jsonValue.getId(), "Second setId call should overwrite the previous value.");
    }

    @Test
    void referenceIdThenSetIdShouldReturnSetId() {
        // reference id should be ignored by getId()
        jsonValue.setReferenceId(999L);
        jsonValue.setId(777L);
        assertEquals(777L, jsonValue.getId(), "After setting a reference id and then a normal id, getId() must return the normal id.");
    }

    @Test
    void clearResetsIdToDefault() {
        jsonValue.setId(12345L);
        // clear should revert id to -1
        jsonValue.clear();
        assertEquals(-1L, jsonValue.getId(), "Calling clear() must reset the id to its default value (-1).");
    }

    @Test
    void onlyReferenceIdDoesNotChangeId() {
        jsonValue.setReferenceId(777L);
        assertEquals(-1L, jsonValue.getId(), "Setting only a reference id must leave the primary id unchanged.");
    }

    @Test
    void anonymousSubclassHasDefaultId() {
        JsonValue anonymous = new JsonValue() {

            @Override
            public boolean isArray() {
                return false;
            }

            @Override
            public void clear() {
                // No‑op for this test
            }
        };
        assertEquals(-1L, anonymous.getId(), "A freshly instantiated anonymous subclass must have the default id of -1.");
    }
}
