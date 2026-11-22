package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonValue_setFinishedTarget_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} used for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }

        /**
         * Override to store the target and return it (the default implementation
         *  in the library may have additional logic that is not needed for this
         *  unit‑test).
         */
        @Override
        public Object setTarget(Object target) {
            this.target = target;
            return target;
        }

        // The remaining methods are already concrete in the abstract class,
        // but we expose them for readability in the test code.
        @Override
        public Object getTarget() {
            return this.target;
        }

        @Override
        public boolean isFinished() {
            return this.isFinished;
        }
    }

    /**
     * Counts how many times {@code setTarget} is invoked.
     */
    private static class CountingTestJsonValue extends TestJsonValue {

        int callCount = 0;

        @Override
        public Object setTarget(Object target) {
            callCount++;
            return super.setTarget(target);
        }
    }

    /**
     * Returns a transformed value (uppercase string) instead of the supplied one.
     */
    private static class TransformingTestJsonValue extends TestJsonValue {

        @Override
        public Object setTarget(Object target) {
            if (target instanceof String) {
                String transformed = ((String) target).toUpperCase();
                this.target = transformed;
                return transformed;
            }
            return super.setTarget(target);
        }
    }

    /**
     * Records the exact argument passed to {@code setTarget}.
     */
    private static class ArgumentRecordingTestJsonValue extends TestJsonValue {

        Object receivedArgument = null;

        @Override
        public Object setTarget(Object target) {
            receivedArgument = target;
            return super.setTarget(target);
        }
    }

    /**
     * Throws a supplied unchecked exception when {@code setTarget} is called.
     */
    private static class ExceptionThrowingTestJsonValue extends TestJsonValue {

        final RuntimeException toThrow;

        ExceptionThrowingTestJsonValue(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Object setTarget(Object target) {
            throw toThrow;
        }
    }

    /**
     * Dereferences the argument without a null‑check, causing NPE for null inputs.
     */
    private static class NullDereferencingTestJsonValue extends TestJsonValue {

        @Override
        public Object setTarget(Object target) {
            // Force a NullPointerException if target is null
            // NPE when target == null
            int len = ((String) target).length();
            this.target = target;
            return target;
        }
    }

    /**
     * Accepts only String arguments, otherwise throws IllegalArgumentException.
     */
    private static class StringOnlyTestJsonValue extends TestJsonValue {

        @Override
        public Object setTarget(Object target) {
            if (!(target instanceof String)) {
                throw new IllegalArgumentException("Only String allowed");
            }
            return super.setTarget(target);
        }
    }

    /**
     * Throws a user‑defined unchecked exception.
     */
    private static class CustomRuntimeException extends RuntimeException {

        CustomRuntimeException(String msg) {
            super(msg);
        }
    }

    private static class CustomExceptionTestJsonValue extends TestJsonValue {

        @Override
        public Object setTarget(Object target) {
            throw new CustomRuntimeException("custom exception");
        }
    }

    /**
     * Throws an Error (AssertionError) to test Error propagation.
     */
    private static class ErrorThrowingTestJsonValue extends TestJsonValue {

        @Override
        public Object setTarget(Object target) {
            throw new AssertionError("assertion error");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        jsonValue = null;
    }

    @Test
    void setFinishedTarget_setsIsFinishedFlagAndReturnsTarget_whenFinishedTrue() {
        // GIVEN
        String expectedTarget = "finished-object";
        // WHEN
        Object returned = jsonValue.setFinishedTarget(expectedTarget, true);
        // THEN
        assertSame(expectedTarget, returned, "Returned object should be the same as the supplied target");
        assertEquals(expectedTarget, jsonValue.getTarget(), "Internal target should be set correctly");
        assertTrue(jsonValue.isFinished(), "isFinished flag must be true after calling with true");
    }

    @Test
    void setFinishedTarget_setsIsFinishedFlagAndReturnsTarget_whenFinishedFalse() {
        // GIVEN
        Integer expectedTarget = 42;
        // WHEN
        Object returned = jsonValue.setFinishedTarget(expectedTarget, false);
        // THEN
        assertSame(expectedTarget, returned, "Returned object should be the same as the supplied target");
        assertEquals(expectedTarget, jsonValue.getTarget(), "Internal target should be set correctly");
        assertFalse(jsonValue.isFinished(), "isFinished flag must be false after calling with false");
    }

    @Test
    void setFinishedTarget_canBeCalledMultipleTimes_andUpdatesStateEachCall() {
        // GIVEN
        String first = "first";
        String second = "second";
        // WHEN – first call (finished = false)
        jsonValue.setFinishedTarget(first, false);
        // THEN
        assertEquals(first, jsonValue.getTarget());
        assertFalse(jsonValue.isFinished());
        // WHEN – second call (finished = true)
        jsonValue.setFinishedTarget(second, true);
        // THEN
        assertEquals(second, jsonValue.getTarget(), "Target should be overwritten by the second call");
        assertTrue(jsonValue.isFinished(), "isFinished flag should reflect the most recent call");
    }

    @Test
    void setFinishedTarget_callsSetTargetExactlyOnce() {
        CountingTestJsonValue counting = new CountingTestJsonValue();
        Object returned = counting.setFinishedTarget("callCountObject", true);
        assertEquals(1, counting.callCount, "setTarget should be invoked exactly once");
        assertSame("callCountObject", returned);
        assertTrue(counting.isFinished());
    }

    @Test
    void setFinishedTarget_returnsTransformedValue_whenSetTargetOverridesReturn() {
        TransformingTestJsonValue transforming = new TransformingTestJsonValue();
        Object returned = transforming.setFinishedTarget("originalString", true);
        assertEquals("ORIGINALSTRING", returned, "Returned value should be the transformed uppercase string");
        assertEquals("ORIGINALSTRING", transforming.getTarget(), "Internal target must reflect the transformed value");
        assertTrue(transforming.isFinished());
    }

    @Test
    void setFinishedTarget_propagatesRuntimeException_andSetsFlagFirst() {
        RuntimeException runtimeEx = new RuntimeException("runtime failure");
        ExceptionThrowingTestJsonValue throwing = new ExceptionThrowingTestJsonValue(runtimeEx);
        RuntimeException caught = assertThrows(RuntimeException.class, () -> throwing.setFinishedTarget("triggerException", false));
        assertSame(runtimeEx, caught, "The original RuntimeException must be propagated");
        assertFalse(throwing.isFinished(), "isFinished flag should be set to false before exception bubbles up");
    }

    @Test
    void setFinishedTarget_propagatesCustomRuntimeException_andSetsFlagFirst() {
        CustomExceptionTestJsonValue custom = new CustomExceptionTestJsonValue();
        CustomRuntimeException caught = assertThrows(CustomRuntimeException.class, () -> custom.setFinishedTarget("triggerCustom", true));
        assertEquals("custom exception", caught.getMessage());
        assertTrue(custom.isFinished(), "isFinished flag should be true before the custom exception propagates");
    }

    @Test
    void setFinishedTarget_propagatesError_andSetsFlagFirst() {
        ErrorThrowingTestJsonValue errorThrower = new ErrorThrowingTestJsonValue();
        AssertionError caught = assertThrows(AssertionError.class, () -> errorThrower.setFinishedTarget("triggerError", false));
        assertEquals("assertion error", caught.getMessage());
        assertFalse(errorThrower.isFinished(), "isFinished flag should be false before the Error propagates");
    }

    @Test
    void setFinishedTarget_handlesNullTarget_andSetsFlagTrue() {
        Object returned = jsonValue.setFinishedTarget(null, true);
        assertNull(returned, "Returned value should be null when input is null");
        assertNull(jsonValue.getTarget(), "Internal target should be null");
        assertTrue(jsonValue.isFinished(), "isFinished flag must be true even for null target");
    }

    @Test
    void setFinishedTarget_handlesNullTarget_andSetsFlagFalse() {
        Object returned = jsonValue.setFinishedTarget(null, false);
        assertNull(returned);
        assertNull(jsonValue.getTarget());
        assertFalse(jsonValue.isFinished());
    }

    @Test
    void setFinishedTarget_propagatesNullPointerException_andSetsFlagFirst() {
        NullDereferencingTestJsonValue npd = new NullDereferencingTestJsonValue();
        NullPointerException caught = assertThrows(NullPointerException.class, () -> npd.setFinishedTarget(null, true));
        assertTrue(npd.isFinished(), "isFinished flag should be true before NPE propagates");
    }

    @Test
    void setFinishedTarget_recordsExactArgumentPassedToSetTarget() {
        ArgumentRecordingTestJsonValue recorder = new ArgumentRecordingTestJsonValue();
        String arg = "verifiedObject";
        recorder.setFinishedTarget(arg, true);
        assertSame(arg, recorder.receivedArgument, "setTarget must receive the exact object supplied to setFinishedTarget");
        assertTrue(recorder.isFinished());
        assertEquals(arg, recorder.getTarget());
    }

    @Test
    void setFinishedTarget_throwsIllegalArgumentException_forNonStringAndSetsFlag() {
        StringOnlyTestJsonValue onlyString = new StringOnlyTestJsonValue();
        IllegalArgumentException caught = assertThrows(IllegalArgumentException.class, () -> onlyString.setFinishedTarget(12345, false));
        assertEquals("Only String allowed", caught.getMessage());
        assertFalse(onlyString.isFinished(), "isFinished flag should reflect the passed boolean even when exception occurs");
    }

    @Test
    void setFinishedTarget_multipleCalls_updateStateIndependently() {
        CountingTestJsonValue counting = new CountingTestJsonValue();
        // first call
        counting.setFinishedTarget("firstObject", false);
        assertEquals("firstObject", counting.getTarget());
        assertFalse(counting.isFinished());
        // second call
        counting.setFinishedTarget("secondObject", true);
        assertEquals("secondObject", counting.getTarget());
        assertTrue(counting.isFinished());
        assertEquals(2, counting.callCount, "setTarget must be invoked for each call");
    }

    @Test
    void setFinishedTarget_flagUpdateNeverThrows() {
        // This test simply ensures the normal path works – any failure would be a test bug.
        Object returned = jsonValue.setFinishedTarget("anyObject", true);
        assertSame("anyObject", returned);
        assertTrue(jsonValue.isFinished());
    }
}
