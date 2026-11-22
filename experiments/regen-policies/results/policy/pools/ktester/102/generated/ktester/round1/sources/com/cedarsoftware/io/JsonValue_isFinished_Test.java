package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class JsonValue_isFinished_Test {

    /**
     * Minimal concrete subclass of {@link JsonValue} used for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract methods are already implemented in {@link JsonValue},
        // but we expose them here to keep the subclass minimal.
    }

    private static Stream<Arguments> provideSetFinishedTargetScenarios() {
        return Stream.of(Arguments.of("dummy", true, true), Arguments.of(null, false, false), Arguments.of("first", true, true), Arguments.of(null, true, true));
    }

    @Test
    void isFinished_ShouldReturnFalse_ByDefault() {
        JsonValue json = new TestJsonValue();
        assertFalse(json.isFinished(), "A newly created JsonValue instance must report isFinished == false.");
    }

    @Test
    void isFinished_ShouldReturnTrue_AfterCallingSetFinished() {
        JsonValue json = new TestJsonValue();
        // mutate the internal flag
        json.setFinished();
        assertTrue(json.isFinished(), "After invoking setFinished(), isFinished() must return true.");
    }

    @Test
    void isFinished_ShouldReflectValuePassedToSetFinishedTarget() {
        JsonValue json = new TestJsonValue();
        Object expectedTarget = "sample target";
        // setFinishedTarget should set both the target object and the finished flag
        json.setFinishedTarget(expectedTarget, true);
        assertTrue(json.isFinished(), "setFinishedTarget(..., true) must cause isFinished() to return true.");
        assertEquals(expectedTarget, json.getTarget(), "The target supplied to setFinishedTarget must be stored and retrievable via getTarget().");
    }

    @Test
    void isFinished_ShouldRemainFalse_WhenSetFinishedTargetCalledWithFalse() {
        JsonValue json = new TestJsonValue();
        Object expectedTarget = "another target";
        // setFinishedTarget with false should not mark the value as finished
        json.setFinishedTarget(expectedTarget, false);
        assertFalse(json.isFinished(), "setFinishedTarget(..., false) must leave isFinished() as false.");
        assertEquals(expectedTarget, json.getTarget(), "The target should still be stored even when the finished flag is false.");
    }

    @Test
    void isFinished_MultipleCallsToSetFinished_ShouldStayTrue() {
        JsonValue json = new TestJsonValue();
        json.setFinished();
        // second call – should be idempotent
        json.setFinished();
        assertTrue(json.isFinished(), "Multiple calls to setFinished() must leave isFinished() true.");
    }

    @ParameterizedTest(name = "{index}: setFinishedTarget({0}, {1}) => {2}")
    @MethodSource("provideSetFinishedTargetScenarios")
    void isFinished_ViaSetFinishedTarget(Object target, boolean flag, boolean expected) {
        JsonValue json = new TestJsonValue();
        json.setFinishedTarget(target, flag);
        assertEquals(expected, json.isFinished(), "setFinishedTarget(" + target + ", " + flag + ") should result in isFinished() == " + expected);
        assertEquals(target, json.getTarget(), "The target supplied to setFinishedTarget must be stored and retrievable via getTarget().");
    }

    @Test
    void isFinished_ToggleFinishedFlagViaSetFinishedTarget() {
        JsonValue json = new TestJsonValue();
        // first call sets flag to true
        json.setFinishedTarget("first", true);
        assertTrue(json.isFinished(), "After first setFinishedTarget(true) flag must be true.");
        // second call resets flag to false
        json.setFinishedTarget("second", false);
        assertFalse(json.isFinished(), "After second setFinishedTarget(false) flag must be false.");
    }

    @Test
    void isFinished_SetFinishedAfterFalseSetFinishedTarget() {
        JsonValue json = new TestJsonValue();
        // flag false
        json.setFinishedTarget("tmp", false);
        assertFalse(json.isFinished(), "Flag should be false after setFinishedTarget(..., false).");
        // flip to true
        json.setFinished();
        assertTrue(json.isFinished(), "Flag must become true after calling setFinished().");
    }

    @Test
    void isFinished_SetFinishedTargetOverridesPreviousSetFinished() {
        JsonValue json = new TestJsonValue();
        // flag true
        json.setFinished();
        assertTrue(json.isFinished(), "Flag should be true after setFinished().");
        // should clear flag
        json.setFinishedTarget("override", false);
        assertFalse(json.isFinished(), "Calling setFinishedTarget(..., false) must reset the finished flag to false.");
    }

    @Test
    void isFinished_UnrelatedSetters_DoNotChangeFlag_ByDefault() {
        JsonValue json = new TestJsonValue();
        json.setId(123L);
        json.setReferenceId(456L);
        assertFalse(json.isFinished(), "Unrelated setters must not affect the default false finished state.");
    }

    @Test
    void isFinished_UnrelatedSetters_AfterFinishedRemainTrue() {
        JsonValue json = new TestJsonValue();
        // flag becomes true
        json.setFinished();
        json.setId(123456789L);
        json.setReferenceId(987654321L);
        assertTrue(json.isFinished(), "After the object is marked finished, unrelated setters must not clear the flag.");
    }

    @Test
    void isFinished_BoundaryIdValues_DoNotAffectFlag() {
        JsonValue json = new TestJsonValue();
        json.setId(Long.MAX_VALUE);
        assertFalse(json.isFinished(), "Setting a boundary id value must not change the default finished flag.");
    }
}
