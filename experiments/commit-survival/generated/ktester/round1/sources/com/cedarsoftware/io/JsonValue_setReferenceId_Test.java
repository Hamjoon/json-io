package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonValue_setReferenceId_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass used only for testing the abstract {@code JsonValue}.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract methods are already implemented in the parent class,
        // so no further overrides are required for the purpose of these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        jsonValue = null;
    }

    private static Stream<Arguments> provideSimpleReferenceIds() {
        return Stream.of(Arguments.of(123L), Arguments.of(null), // overwrite scenario will be covered later
        Arguments.of(456L));
    }

    private static Stream<Arguments> provideBoundaryReferenceIds() {
        return Stream.of(Arguments.of(Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE), Arguments.of(0L), Arguments.of(-1L));
    }

    @Test
    void setReferenceId_storesGivenLong() {
        // given
        Long expectedRefId = 12345L;
        // when
        jsonValue.setReferenceId(expectedRefId);
        // then
        assertEquals(expectedRefId, jsonValue.getReferenceId(), "The reference id should be stored exactly as supplied.");
    }

    @Test
    void setReferenceId_allowsNullValue() {
        // given
        Long nullRefId = null;
        // when
        jsonValue.setReferenceId(nullRefId);
        // then
        assertNull(jsonValue.getReferenceId(), "The reference id should be null when a null value is supplied.");
    }

    @Test
    void setReferenceId_doesNotAffectOtherState() {
        // given
        Long refId = 42L;
        jsonValue.setReferenceId(refId);
        // capture other fields that should remain untouched
        // default -1L
        long originalId = jsonValue.getId();
        // default null
        Class<?> originalJavaType = jsonValue.getJavaType();
        // default 0
        int originalLine = jsonValue.getLine();
        // default 0
        int originalCol = jsonValue.getCol();
        // when
        jsonValue.setReferenceId(99L);
        // then
        assertEquals(originalId, jsonValue.getId(), "Id field must stay unchanged.");
        assertEquals(originalJavaType, jsonValue.getJavaType(), "javaType field must stay unchanged.");
        assertEquals(originalLine, jsonValue.getLine(), "line field must stay unchanged.");
        assertEquals(originalCol, jsonValue.getCol(), "col field must stay unchanged.");
    }

    @ParameterizedTest(name = "{index}: setReferenceId({0}) → getReferenceId() = {0}")
    @MethodSource("provideSimpleReferenceIds")
    void setReferenceId_storesAndReturnsGivenValue(Long input) {
        // when
        jsonValue.setReferenceId(input);
        // then
        assertEquals(input, jsonValue.getReferenceId(), "The reference id should be stored exactly as supplied.");
    }

    @Test
    void setReferenceId_overwritesExistingValue() {
        // given
        jsonValue.setReferenceId(111L);
        assertEquals(111L, jsonValue.getReferenceId());
        // when
        jsonValue.setReferenceId(222L);
        // then
        assertEquals(222L, jsonValue.getReferenceId(), "The reference id should be overwritten with the new value.");
    }

    @ParameterizedTest(name = "{index}: setReferenceId({0})")
    @MethodSource("provideBoundaryReferenceIds")
    void setReferenceId_boundaryValues(Long boundaryValue) {
        jsonValue.setReferenceId(boundaryValue);
        assertEquals(boundaryValue, jsonValue.getReferenceId(), "Boundary value should be stored and returned unchanged.");
    }

    @Test
    void setReferenceId_doesNotAffectOtherState_fieldsRemainUnchanged() {
        // given: set some unrelated fields
        // internal id field
        jsonValue.setId(5L);
        // javaType field
        jsonValue.setJavaType(String.class);
        // capture original values
        long originalId = jsonValue.getId();
        Class<?> originalJavaType = jsonValue.getJavaType();
        int originalLine = jsonValue.getLine();
        int originalCol = jsonValue.getCol();
        // when
        jsonValue.setReferenceId(99L);
        // then: only refId changes
        assertEquals(originalId, jsonValue.getId(), "Id field must stay unchanged.");
        assertEquals(originalJavaType, jsonValue.getJavaType(), "javaType field must stay unchanged.");
        assertEquals(originalLine, jsonValue.getLine(), "line field must stay unchanged.");
        assertEquals(originalCol, jsonValue.getCol(), "col field must stay unchanged.");
    }

    @Test
    void setReferenceId_assignSameValueAgain_hasNoSideEffects() {
        // given
        jsonValue.setReferenceId(222L);
        Long before = jsonValue.getReferenceId();
        // when
        jsonValue.setReferenceId(222L);
        Long after = jsonValue.getReferenceId();
        // then
        assertEquals(before, after, "Re‑assigning the same reference id should leave the value unchanged.");
    }

    @Test
    void setReferenceId_nullAfterNonNull_clearsReferenceId() {
        // given a non‑null value first
        jsonValue.setReferenceId(333L);
        assertNotNull(jsonValue.getReferenceId());
        // when clearing with null
        jsonValue.setReferenceId(null);
        // then
        assertNull(jsonValue.getReferenceId(), "Passing null should clear the stored reference id.");
    }

    @Test
    void setReferenceId_newLongInstance_isStoredCorrectly() {
        // given an explicitly constructed Long object
        // deliberate use of constructor for the test case
        Long supplied = new Long(333L);
        // when
        jsonValue.setReferenceId(supplied);
        // then
        Long stored = jsonValue.getReferenceId();
        assertNotNull(stored, "Stored reference id should not be null.");
        assertEquals(supplied.longValue(), stored.longValue(), "Stored Long value must be equal to the supplied one.");
        // The test description mentions “object identity/equality handling”; we verify equality,
        // not necessarily identity, because the implementation may store the same instance or a copy.
        assertTrue(supplied.equals(stored), "The stored Long should be equal (via equals) to the supplied instance.");
    }
}