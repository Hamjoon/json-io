package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Type;
import java.util.stream.Stream;

class JsonValue_isFinished_Test {

    private TestJsonValue jsonValue;

    /**
     * Concrete implementation of {@link JsonValue} used for testing.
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
        // Clear reference for GC; not strictly required but keeps the pattern consistent.
        jsonValue = null;
    }

    /**
     * Provides a stream of mutator actions that do not affect the {@code isFinished}
     * flag. Each element is a {@link Runnable} that performs one mutator call.
     */
    private static Stream<Runnable> nonFinishingMutators() {
        return Stream.of(() -> new TestJsonValue().setId(12345L), () -> new TestJsonValue().setReferenceId(6789L), () -> new TestJsonValue().setTarget(new Object()), () -> new TestJsonValue().setType(String.class));
    }

    @Test
    @DisplayName("Default state of isFinished() should be false")
    void testIsFinishedDefaultFalse() {
        assertFalse(jsonValue.isFinished(), "A newly created JsonValue instance must report isFinished == false");
    }

    @Test
    @DisplayName("Calling setFinished() toggles isFinished to true")
    void testSetFinishedChangesFlag() {
        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished(), "After invoking setFinished(), isFinished should be true");
    }

    @Test
    @DisplayName("setFinishedTarget(Object, true) sets the flag and the target")
    void testSetFinishedTargetTrue() {
        Object expectedTarget = new Object();
        // The method returns the previous target; we are not interested in that value here.
        jsonValue.setFinishedTarget(expectedTarget, true);
        assertTrue(jsonValue.isFinished(), "setFinishedTarget(..., true) must set isFinished to true");
        assertSame(expectedTarget, jsonValue.getTarget(), "The target supplied to setFinishedTarget should be stored");
    }

    @Test
    @DisplayName("setFinishedTarget(Object, false) does not set the finished flag")
    void testSetFinishedTargetFalseDoesNotSetFinished() {
        Object expectedTarget = new Object();
        jsonValue.setFinishedTarget(expectedTarget, false);
        assertFalse(jsonValue.isFinished(), "setFinishedTarget(..., false) must leave isFinished as false");
        assertSame(expectedTarget, jsonValue.getTarget(), "The target should still be stored even when isFinished is false");
    }

    @Test
    @DisplayName("Repeated setFinished() calls keep flag true")
    void testRepeatedSetFinished() {
        jsonValue.setFinished();
        // second call should have no adverse effect
        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished(), "Calling setFinished() multiple times must leave isFinished true");
    }

    @Test
    @DisplayName("setFinished() then setFinishedTarget(..., false) resets flag")
    void testSetFinishedThenSetFinishedTargetFalse() {
        // flag becomes true
        jsonValue.setFinished();
        // should reset to false
        jsonValue.setFinishedTarget(new Object(), false);
        assertFalse(jsonValue.isFinished(), "After setFinished() followed by setFinishedTarget(..., false) the flag must be false");
    }

    @Test
    @DisplayName("setFinishedTarget(..., true) then setFinished() keeps flag true")
    void testSetFinishedTargetTrueThenSetFinished() {
        jsonValue.setFinishedTarget(new Object(), true);
        // should remain true
        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished(), "Flag must stay true after setFinishedTarget(..., true) followed by setFinished()");
    }

    @Test
    @DisplayName("setFinishedTarget(..., false) then setFinished() sets flag true")
    void testSetFinishedTargetFalseThenSetFinished() {
        jsonValue.setFinishedTarget(new Object(), false);
        // should turn true
        jsonValue.setFinished();
        assertTrue(jsonValue.isFinished(), "Flag must become true after setFinishedTarget(..., false) followed by setFinished()");
    }

    @Test
    @DisplayName("setFinishedTarget true then false overrides flag to false")
    void testSetFinishedTargetTrueThenFalseOverrides() {
        // flag true
        jsonValue.setFinishedTarget(new Object(), true);
        // should override to false
        jsonValue.setFinishedTarget(new Object(), false);
        assertFalse(jsonValue.isFinished(), "A later setFinishedTarget(..., false) must override a previous true flag");
    }

    @ParameterizedTest(name = "{index}: non‑finishing mutator should keep isFinished false")
    @MethodSource("nonFinishingMutators")
    @DisplayName("Non‑finishing mutators do not affect flag")
    void testNonFinishingMutatorsDoNotAffectFlag(Runnable mutator) {
        // Arrange a fresh instance
        TestJsonValue fresh = new TestJsonValue();
        // Act: invoke the mutator
        mutator.run();
        // Assert: flag remains false
        assertFalse(fresh.isFinished(), "Invoking a non‑finishing mutator must not change isFinished flag");
    }
}
