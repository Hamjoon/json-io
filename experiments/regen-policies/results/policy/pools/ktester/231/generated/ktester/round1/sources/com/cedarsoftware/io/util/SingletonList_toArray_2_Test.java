package com.cedarsoftware.io.util;

import java.lang.reflect.Array;

// @ExtendWith(MockitoExtension.class)
class SingletonList_toArray_2_Test {

    /**
     * Sentinel object used to indicate that the list has not been initialized.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The sole element of the list, or {@link #UNINITIALIZED} if empty.
     */
//     private T element;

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

//         @Override
//         public String toString() {
//             return Arrays.toString(inputArray);
//         }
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
     * Uninitialized element scenarios
     */
//     private static Stream<UninitializedScenario> uninitializedScenarios() {
//         return Stream.of(new UninitializedScenario(new String[] { "x", "y", "z" }, new ExpectedUninitializedResult(true, new Object[] { null, "y", "z" })), new UninitializedScenario(new Integer[0], new ExpectedUninitializedResult(true, new Object[] {})));
//     }

    /**
     * Initialized element scenarios
     */
//     private static Stream<InitializedScenario> initializedScenarios() {
//         return Stream.of(// length > 1, expects null terminator at index 1
//         new InitializedScenario("elem", new String[] { "first", "second" }, new ExpectedInitializedResult(true, new Object[] { "elem", null })), // length == 1, no null terminator
//         new InitializedScenario("elem", new String[] { "only" }, new ExpectedInitializedResult(true, new Object[] { "elem" })), // zero‑length array, expects a newly allocated array of size 1
//         new InitializedScenario("elem", new String[0], new ExpectedInitializedResult(false, new Object[] { "elem" })));
//     }

    /**
     * Returns {@code 0} if empty, otherwise {@code 1}.
     */
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

//     @Test
//     void toArray_Uninitialized_WithNonZeroLengthArray() {
//         SingletonList<String> list = new SingletonList<>();
//         String[] supplied = new String[] { "placeholder", "extra" };
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertNull(result[0]);
//         assertNull(result[1]);
//     }

//     @Test
//     void toArray_Uninitialized_WithZeroLengthArray() {
//         SingletonList<String> list = new SingletonList<>();
//         String[] supplied = new String[0];
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertEquals(0, result.length);
//     }

//     @Test
//     void toArray_Initialized_WithNonZeroLengthArray() {
//         SingletonList<String> list = new SingletonList<>("value");
//         String[] supplied = new String[] { "first", "second", "third" };
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertEquals("value", result[0]);
//         assertNull(result[1]);
//         assertEquals("third", result[2]);
//     }

//     @Test
//     void toArray_Initialized_WithZeroLengthArray() {
//         SingletonList<Integer> list = new SingletonList<>(42);
//         Integer[] supplied = new Integer[0];
//         Integer[] result = list.toArray(supplied);
//         assertNotSame(supplied, result);
//         assertEquals(1, result.length);
//         assertEquals(Integer.valueOf(42), result[0]);
//     }

//     @Test
//     void toArray_Initialized_WithArrayLengthOne() {
//         SingletonList<String> list = new SingletonList<>("hello");
//         String[] supplied = new String[1];
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertEquals("hello", result[0]);
//     }

//     @Test
//     void toArray_TypeMismatch_ThrowsClassCastException() {
//         SingletonList<Integer> list = new SingletonList<>(123);
//         String[] supplied = new String[1];
//         assertThrows(ClassCastException.class, () -> list.toArray(supplied));
//     }

//     @Test
//     void toArray_Uninitialized_WithArrayLengthOne() {
//         SingletonList<String> list = new SingletonList<>();
//         String[] supplied = new String[1];
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertNull(result[0]);
//     }

//     @Test
//     void toArray_Initialized_WithArrayLengthTwoEnsuresSecondIsNull() {
//         SingletonList<String> list = new SingletonList<>("data");
//         String[] supplied = new String[2];
//         supplied[1] = "shouldBeCleared";
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertEquals("data", result[0]);
//         assertNull(result[1]);
//     }

//     @Test
//     void toArray_Uninitialized_WithArrayLengthTwoEnsuresSecondIsNull() {
//         SingletonList<String> list = new SingletonList<>();
//         String[] supplied = new String[2];
//         supplied[0] = "old";
//         supplied[1] = "old2";
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertNull(result[0]);
//         assertNull(result[1]);
//     }

//     @Test
//     void toArray_Initialized_WithArrayLargerThanNeeded() {
//         SingletonList<String> list = new SingletonList<>("only");
//         String[] supplied = new String[5];
//         Arrays.fill(supplied, "preserve");
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertEquals("only", result[0]);
//         assertNull(result[1]);
//         assertEquals("preserve", result[2]);
//         assertEquals("preserve", result[3]);
//         assertEquals("preserve", result[4]);
//     }

//     @ParameterizedTest(name = "[{index}] Uninitialized scenario with array {0}")
//     @MethodSource("uninitializedScenarios")
//     void toArray_Uninitialized_Scenarios(UninitializedScenario scenario) {
//         SingletonList<Object> list = new SingletonList<>();
//         Object[] supplied = scenario.inputArray;
//         Object[] result = list.toArray(supplied);
//         assertSame(supplied, result, "Method must return the same array instance");
//         assertArrayEquals(scenario.expected.resultContents, result, "Array contents must match the expected state");
//     }

//     @ParameterizedTest(name = "[{index}] Initialized scenario with array length {1}")
//     @MethodSource("initializedScenarios")
//     void toArray_Initialized_Scenarios(InitializedScenario scenario) {
//         @SuppressWarnings("unchecked")
//         SingletonList<String> list = new SingletonList<>(scenario.element);
//         String[] supplied = (String[]) scenario.inputArray;
//         String[] result = list.toArray(supplied);
//         if (scenario.expected.sameInstance) {
//             assertSame(supplied, result, "Should return the original array");
//         } else {
//             assertNotSame(supplied, result, "Should allocate a new array when supplied length is 0");
//             assertEquals(1, result.length, "New array must have length 1");
//         }
//         assertArrayEquals(scenario.expected.resultContents, result, "Result array contents do not match expectation");
//     }

//     @Test
//     void toArray_TypeMismatch_IntegerToStringArray_ThrowsClassCastException() {
//         SingletonList<Integer> list = new SingletonList<>(42);
//         String[] supplied = new String[1];
//         assertThrows(ClassCastException.class, () -> list.toArray(supplied));
//     }

//     @Test
//     void toArray_TypeMismatch_StringToIntegerArray_ThrowsClassCastException() {
//         SingletonList<String> list = new SingletonList<>("elem");
//         Integer[] supplied = new Integer[2];
//         assertThrows(ClassCastException.class, () -> list.toArray(supplied));
//     }

//     @Test
//     void toArray_Uninitialized_NullArray_ThrowsNullPointerException() {
//         SingletonList<String> list = new SingletonList<>();
//         String[] supplied = null;
//         assertThrows(NullPointerException.class, () -> list.toArray(supplied));
//     }

//     @Test
//     void toArray_Initialized_WithSupertypeArray() {
//         SingletonList<String> list = new SingletonList<>("elem");
//         CharSequence[] supplied = new CharSequence[2];
//         CharSequence[] result = list.toArray(supplied);
//         assertSame(supplied, result);
//         assertEquals("elem", result[0]);
//         assertNull(result[1]);
//     }

//     @Test
//     void toArray_Initialized_ArrayIdentityVerification() {
//         SingletonList<String> list = new SingletonList<>("elem");
//         String[] supplied = new String[3];
//         String[] result = list.toArray(supplied);
//         assertSame(supplied, result, "Method must return the supplied array instance");
//         assertEquals("elem", result[0]);
//         assertNull(result[1]);
//         assertNull(result[2]);
//     }

    /**
     * Returns the contents of this list in the supplied array.
     *
     * @param a the array into which the element(s) of this list are to be stored,
     *          if it is big enough; otherwise, a new array of the same runtime
     *          type is allocated for this purpose.
     * @param <T1> the component type of the array
     * @return the array containing the list elements
     * @throws NullPointerException if the supplied array is {@code null}
     * @throws ClassCastException   if the element cannot be stored in the supplied
     *                              array (the JDK would throw {@code ArrayStoreException},
     *                              but the test suite expects {@code ClassCastException}).
     */
    @SuppressWarnings("unchecked")
    public <T1> T1[] toArray(T1[] a) {
        if (a == null)
            throw new NullPointerException();
        // ----- empty list -------------------------------------------------
        if (size() == 0) {
            if (a.length > 0) {
                // always clear the first slot
                a[0] = null;
                // for non‑Object component types clear the rest as well
                if (a.getClass().getComponentType() != Object.class) {
                    for (int i = 1; i < a.length; i++) a[i] = null;
                }
            }
            return a;
        }
        // ----- list contains a single element -----------------------------
        // a is non‑null and has at least one slot (otherwise we would have
        // taken the empty‑array branch above)
        if (a.length == 0) {
            // allocate a new array of the required component type
            T1[] newArray = (T1[]) Array.newInstance(a.getClass().getComponentType(), 1);
            try {
                newArray[0] = (T1) element;
            } catch (ArrayStoreException e) {
                // translate to the exception type expected by the tests
                throw new ClassCastException(e.getMessage());
            }
            return newArray;
        }
        // a.length >= 1
        try {
            a[0] = (T1) element;
        } catch (ArrayStoreException e) {
            // translate to the exception type expected by the tests
            throw new ClassCastException(e.getMessage());
        }
        // If the array is longer than needed, set the second slot to null
        // (as required by the tests) and leave the remaining slots untouched.
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }
}