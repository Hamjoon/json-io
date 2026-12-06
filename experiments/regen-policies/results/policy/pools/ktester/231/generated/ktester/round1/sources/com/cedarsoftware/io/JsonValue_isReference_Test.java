package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class JsonValue_isReference_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass used only for testing {@code isReference()}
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
        // Clear reference to help GC; not strictly necessary.
        jsonValue = null;
    }

//     private static Stream<Arguments> referenceIdNotSetProvider() {
//         return Stream.of(Arguments.of("Default instance – refId is null", (Runnable) () -> {
//             /* no action */
//         }, false), Arguments.of("Explicitly set refId to null", (Runnable) () -> jsonValue.setReferenceId(null), false));
//     }

    private static Stream<Arguments> referenceIdSetProvider() {
        return Stream.of(Arguments.of("Non‑null positive id (123L)", 123L, true), Arguments.of("Zero id (0L) – still non‑null", 0L, true));
    }

    private static Stream<Arguments> referenceIdMutationProvider() {
        return Stream.of(Arguments.of("Set to 42L then to null → not a reference", 42L, null, false), Arguments.of("Set to 42L then to 99L → still a reference", 42L, 99L, true));
    }

    private static Stream<Arguments> referenceIdEdgeValuesProvider() {
        return Stream.of(Arguments.of("Long.MAX_VALUE", Long.MAX_VALUE, true), Arguments.of("Long.MIN_VALUE", Long.MIN_VALUE, true), Arguments.of("Negative non‑MIN value (-123L)", -123L, true));
    }

//     private static Stream<Arguments> referenceIdAfterOtherChangesProvider() {
//         return Stream.of(Arguments.of("Set refId then set explicit id – reference flag stays true", (Runnable) () -> {
//             jsonValue.setReferenceId(7L);
//             jsonValue.setId(7L);
//         }, true), Arguments.of("Set refId then set target – reference flag stays true", (Runnable) () -> {
//             jsonValue.setReferenceId(7L);
//             jsonValue.setTarget(new Object());
//         }, true), Arguments.of("Set target only – no reference id, should be false", (Runnable) () -> jsonValue.setTarget(new Object()), false));
//     }

    @Test
    @DisplayName("isReference() returns false when refId is never set")
    void isReference_ReturnsFalse_ByDefault() {
        // Given: a freshly created JsonValue instance (refId == null)
        // When: we query isReference()
        boolean result = jsonValue.isReference();
        // Then: it should be false
        assertFalse(result, "New JsonValue should not be a reference");
    }

    @Test
    @DisplayName("isReference() returns true after setReferenceId(Long) with non‑null value")
    void isReference_ReturnsTrue_AfterSettingReferenceId() {
        // Given: a JsonValue instance with a non‑null reference id
        Long expectedRefId = 42L;
        jsonValue.setReferenceId(expectedRefId);
        // When: we query isReference()
        boolean result = jsonValue.isReference();
        // Then: it should be true
        assertTrue(result, "JsonValue should be a reference after setReferenceId is called with a non‑null value");
        assertEquals(expectedRefId, jsonValue.getReferenceId(), "The stored reference id should match the value that was set");
    }

    @Test
    @DisplayName("isReference() returns false after setReferenceId(Long) with null")
    void isReference_ReturnsFalse_AfterSettingReferenceIdToNull() {
        // Given: a JsonValue instance where we explicitly set a null reference id
        jsonValue.setReferenceId(null);
        // When: we query isReference()
        boolean result = jsonValue.isReference();
        // Then: it should be false
        assertFalse(result, "JsonValue should not be a reference when reference id is set to null");
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("referenceIdNotSetProvider")
    void referenceIdNotSet(String description, Runnable setup, boolean expected) {
        // Apply the custom setup (may be a no‑op)
        setup.run();
        // Exercise
        boolean actual = jsonValue.isReference();
        // Verify
        assertEquals(expected, actual, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("referenceIdSetProvider")
    void referenceIdSet(String description, Long refId, boolean expected) {
        jsonValue.setReferenceId(refId);
        boolean actual = jsonValue.isReference();
        assertEquals(expected, actual, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("referenceIdMutationProvider")
    void referenceIdMutation(String description, Long first, Long second, boolean expected) {
        jsonValue.setReferenceId(first);
        jsonValue.setReferenceId(second);
        boolean actual = jsonValue.isReference();
        assertEquals(expected, actual, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("referenceIdEdgeValuesProvider")
    void referenceIdEdgeValues(String description, Long edgeValue, boolean expected) {
        jsonValue.setReferenceId(edgeValue);
        boolean actual = jsonValue.isReference();
        assertEquals(expected, actual, description);
    }

    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("referenceIdAfterOtherChangesProvider")
    void referenceIdAfterOtherChanges(String description, Runnable setup, boolean expected) {
        // Apply the supplied setup (may set refId, id, target, etc.)
        setup.run();
        boolean actual = jsonValue.isReference();
        assertEquals(expected, actual, description);
    }
}