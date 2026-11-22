package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Array;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_toArray_2_Test {

    /**
     * Container for an uninitialized test case.
     */
    private static final class UninitializedScenario {

        final Object[] inputArray;

        final ExpectedUninitializedResult expected;

        UninitializedScenario(Object[] inputArray, ExpectedUninitializedResult expected) {
            this.inputArray = inputArray;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return Arrays.toString(inputArray);
        }
    }

    private static final class ExpectedUninitializedResult {

        final boolean sameInstance;

        final Object[] resultContents;

        ExpectedUninitializedResult(boolean sameInstance, Object[] resultContents) {
            this.sameInstance = sameInstance;
            this.resultContents = resultContents;
        }
    }

    /**
     * Container for an initialized test case.
     */
    private static final class InitializedScenario {

        final String element;

        final Object[] inputArray;

        final ExpectedInitializedResult expected;

        InitializedScenario(String element, Object[] inputArray, ExpectedInitializedResult expected) {
            this.element = element;
            this.inputArray = inputArray;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "element=" + element + ", arrayLen=" + inputArray.length;
        }
    }

    private static final class ExpectedInitializedResult {

        final boolean sameInstance;

        final Object[] resultContents;

        ExpectedInitializedResult(boolean sameInstance, Object[] resultContents) {
            this.sameInstance = sameInstance;
            this.resultContents = resultContents;
        }
    }

    /**
     * Uninitialized element scenarios **
     */
    private static Stream<UninitializedScenario> uninitializedScenarios() {
        return Stream.of(new UninitializedScenario(new String[] { "x", "y", "z" }, new ExpectedUninitializedResult(// same instance
        true, new Object[] { null, "y", "z" })), new UninitializedScenario(new Integer[0], new ExpectedUninitializedResult(true, new Object[] {})));
    }

    /**
     * Initialized element scenarios **
     */
    private static Stream<InitializedScenario> initializedScenarios() {
        return Stream.of(// length > 1, expects null terminator at index 1
        new InitializedScenario("elem", new String[] { "first", "second" }, new ExpectedInitializedResult(true, new Object[] { "elem", null })), // length == 1, no null terminator
        new InitializedScenario("elem", new String[] { "only" }, new ExpectedInitializedResult(true, new Object[] { "elem" })), // zero‑length array, expects a newly allocated array of size 1
        new InitializedScenario("elem", new String[0], new ExpectedInitializedResult(false, new Object[] { "elem" })));
    }

    @Test
    void toArray_Uninitialized_WithNonZeroLengthArray() {
        // element == UNINITIALIZED
        SingletonList<String> list = new SingletonList<>();
        String[] supplied = new String[] { "placeholder", "extra" };
        String[] result = list.toArray(supplied);
        // The same array instance should be returned
        assertSame(supplied, result);
        // First element must be null, second element unchanged (null per contract)
        assertNull(result[0]);
        // because method sets a[1]=null when length>1
        assertNull(result[1]);
    }

    @Test
    void toArray_Uninitialized_WithZeroLengthArray() {
        SingletonList<String> list = new SingletonList<>();
        String[] supplied = new String[0];
        String[] result = list.toArray(supplied);
        // Should return the same zero‑length array
        assertSame(supplied, result);
        assertEquals(0, result.length);
    }

    @Test
    void toArray_Initialized_WithNonZeroLengthArray() {
        SingletonList<String> list = new SingletonList<>("value");
        String[] supplied = new String[] { "first", "second", "third" };
        String[] result = list.toArray(supplied);
        // Same array instance is returned
        assertSame(supplied, result);
        // First element must be the stored value
        assertEquals("value", result[0]);
        // If array length > 1 the second element must be set to null
        assertNull(result[1]);
        // Remaining elements are untouched (remain as they were)
        assertEquals("third", result[2]);
    }

    @Test
    void toArray_Initialized_WithZeroLengthArray() {
        SingletonList<Integer> list = new SingletonList<>(42);
        Integer[] supplied = new Integer[0];
        Integer[] result = list.toArray(supplied);
        // A new array of length 1 must be created
        assertNotSame(supplied, result);
        assertEquals(1, result.length);
        assertEquals(Integer.valueOf(42), result[0]);
    }

    @Test
    void toArray_Initialized_WithArrayLengthOne() {
        SingletonList<String> list = new SingletonList<>("hello");
        String[] supplied = new String[1];
        String[] result = list.toArray(supplied);
        // Same array should be returned, populated with the element
        assertSame(supplied, result);
        assertEquals("hello", result[0]);
    }

    @Test
    void toArray_TypeMismatch_ThrowsClassCastException() {
        SingletonList<Integer> list = new SingletonList<>(123);
        String[] supplied = new String[1];
        // The element (Integer) cannot be cast to String, expect ClassCastException
        assertThrows(ClassCastException.class, () -> list.toArray(supplied));
    }

    @Test
    void toArray_Uninitialized_WithArrayLengthOne() {
        SingletonList<String> list = new SingletonList<>();
        String[] supplied = new String[1];
        String[] result = list.toArray(supplied);
        // Same array returned, first slot set to null
        assertSame(supplied, result);
        assertNull(result[0]);
    }

    @Test
    void toArray_Initialized_WithArrayLengthTwoEnsuresSecondIsNull() {
        SingletonList<String> list = new SingletonList<>("data");
        String[] supplied = new String[2];
        supplied[1] = "shouldBeCleared";
        String[] result = list.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("data", result[0]);
        // method clears second slot
        assertNull(result[1]);
    }

    @Test
    void toArray_Uninitialized_WithArrayLengthTwoEnsuresSecondIsNull() {
        SingletonList<String> list = new SingletonList<>();
        String[] supplied = new String[2];
        supplied[0] = "old";
        supplied[1] = "old2";
        String[] result = list.toArray(supplied);
        assertSame(supplied, result);
        // first slot cleared
        assertNull(result[0]);
        // second slot cleared by method logic (>1)
        assertNull(result[1]);
    }

    @Test
    void toArray_Initialized_WithArrayLargerThanNeeded() {
        SingletonList<String> list = new SingletonList<>("only");
        String[] supplied = new String[5];
        Arrays.fill(supplied, "preserve");
        String[] result = list.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("only", result[0]);
        // method clears second slot
        assertNull(result[1]);
        // The rest of the slots should remain unchanged
        assertEquals("preserve", result[2]);
        assertEquals("preserve", result[3]);
        assertEquals("preserve", result[4]);
    }

    @ParameterizedTest(name = "[{index}] Uninitialized scenario with array {0}")
    @MethodSource("uninitializedScenarios")
    void toArray_Uninitialized_Scenarios(UninitializedScenario scenario) {
        // GIVEN
        // element stays UNINITIALIZED
        SingletonList<Object> list = new SingletonList<>();
        Object[] supplied = scenario.inputArray;
        // WHEN
        Object[] result = list.toArray(supplied);
        // THEN
        assertSame(supplied, result, "Method must return the same array instance");
        assertArrayEquals(scenario.expected.resultContents, result, "Array contents must match the expected state");
    }

    @ParameterizedTest(name = "[{index}] Initialized scenario with array length {1}")
    @MethodSource("initializedScenarios")
    void toArray_Initialized_Scenarios(InitializedScenario scenario) {
        // GIVEN
        @SuppressWarnings("unchecked")
        SingletonList<String> list = new SingletonList<>(scenario.element);
        String[] supplied = (String[]) scenario.inputArray;
        // WHEN
        String[] result = list.toArray(supplied);
        // THEN
        if (scenario.expected.sameInstance) {
            assertSame(supplied, result, "Should return the original array");
        } else {
            assertNotSame(supplied, result, "Should allocate a new array when supplied length is 0");
            assertEquals(1, result.length, "New array must have length 1");
        }
        assertArrayEquals(scenario.expected.resultContents, result, "Result array contents do not match expectation");
    }

    /**
     * Type‑mismatch scenarios **
     */
    @Test
    void toArray_TypeMismatch_IntegerToStringArray_ThrowsClassCastException() {
        SingletonList<Integer> list = new SingletonList<>(42);
        String[] supplied = new String[1];
        assertThrows(ClassCastException.class, () -> list.toArray(supplied));
    }

    @Test
    void toArray_TypeMismatch_StringToIntegerArray_ThrowsClassCastException() {
        SingletonList<String> list = new SingletonList<>("elem");
        Integer[] supplied = new Integer[2];
        assertThrows(ClassCastException.class, () -> list.toArray(supplied));
    }

    /**
     * Uninitialized element edge case – null array **
     */
    @Test
    void toArray_Uninitialized_NullArray_ThrowsNullPointerException() {
        SingletonList<String> list = new SingletonList<>();
        String[] supplied = null;
        assertThrows(NullPointerException.class, () -> list.toArray(supplied));
    }

    /**
     * Initialized element with supertype array (CharSequence[]) **
     */
    @Test
    void toArray_Initialized_WithSupertypeArray() {
        SingletonList<String> list = new SingletonList<>("elem");
        CharSequence[] supplied = new CharSequence[2];
        CharSequence[] result = list.toArray(supplied);
        assertSame(supplied, result);
        assertEquals("elem", result[0]);
        assertNull(result[1]);
    }

    /**
     * Initialized element with larger array – identity verification **
     */
    @Test
    void toArray_Initialized_ArrayIdentityVerification() {
        SingletonList<String> list = new SingletonList<>("elem");
        String[] supplied = new String[3];
        String[] result = list.toArray(supplied);
        assertSame(supplied, result, "Method must return the supplied array instance");
        assertEquals("elem", result[0]);
        // null terminator
        assertNull(result[1]);
        // third slot untouched (remains null as default)
        assertNull(result[2]);
    }
}
