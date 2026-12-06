package com.cedarsoftware.io.util;

import java.lang.reflect.Array;

class SingletonList_toArray_2_Test {

    /**
     * Sentinel object used to denote an un‑initialised list.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The single element stored in the list, or {@link #UNINITIALIZED}.
     */
    private Object element = UNINITIALIZED;

    /**
     * Returns {@code 0} if the list is empty, otherwise {@code 1}.
     */
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

    /**
     * Stores the list's element into the given array at the specified index.
     *
     * @param array the destination array
     * @param idx   the index at which to store the element
     * @param <T1>  the component type of the array
     * @throws ClassCastException if the element cannot be stored because of a
     *                            type incompatibility
     */
    private <T1> void storeElement(T1[] array, int idx) {
        // The element is guaranteed to be non‑null here because size() == 1.
        Class<?> componentType = array.getClass().getComponentType();
        // Perform an explicit type‑compatibility check so that we can throw the
        // expected ClassCastException instead of the JVM's ArrayStoreException.
        if (element != null && !componentType.isInstance(element)) {
            throw new ClassCastException("Cannot store element of type " + element.getClass().getName() + " in an array of type " + componentType.getName());
        }
        // Safe to cast now.
        array[idx] = (T1) element;
    }

//     @Test
//     void toArray_Uninitialized_NonEmptyArray_ShouldSetFirstElementToNull() {
//         // given: an empty SingletonList (element == UNINITIALIZED)
//         SingletonList<String> list = new SingletonList<>();
//         String[] supplied = new String[] { "keep", "unchanged" };
//         // when
//         String[] result = list.toArray(supplied);
//         // then
//         assertSame(supplied, result, "Returned array should be the same instance supplied");
//         assertNull(result[0], "First element must be null for an uninitialized list");
//         assertEquals("unchanged", result[1], "Elements beyond index 0 must remain untouched");
//     }

//     @Test
//     void toArray_Uninitialized_EmptyArray_ShouldReturnSameEmptyArray() {
//         // given: an empty SingletonList and a zero‑length array
//         SingletonList<String> list = new SingletonList<>();
//         String[] supplied = new String[0];
//         // when
//         String[] result = list.toArray(supplied);
//         // then
//         assertSame(supplied, result, "Returned array should be the same empty array supplied");
//         assertEquals(0, result.length, "Array length must remain zero");
//     }

//     @Test
//     void toArray_Initialized_ArrayLengthOne_ShouldPopulateAndReturnSameArray() {
//         // given: a list containing "hello" and an array of length 1
//         SingletonList<String> list = new SingletonList<>("hello");
//         String[] supplied = new String[1];
//         // when
//         String[] result = list.toArray(supplied);
//         // then
//         assertSame(supplied, result, "Returned array should be the same instance supplied");
//         assertEquals("hello", result[0], "First element must contain the stored value");
//     }

//     @Test
//     void toArray_Initialized_ArrayLengthTwo_ShouldPopulateFirstAndNullSecond() {
//         // given: a list containing "world" and an array of length 2
//         SingletonList<String> list = new SingletonList<>("world");
//         String[] supplied = new String[2];
//         supplied[1] = "original";
//         // when
//         String[] result = list.toArray(supplied);
//         // then
//         assertSame(supplied, result, "Returned array should be the same instance supplied");
//         assertEquals("world", result[0], "First element must contain the stored value");
//         assertNull(result[1], "Second element must be set to null");
//     }

//     @Test
//     void toArray_Initialized_ZeroLengthArray_ShouldCreateNewArray() {
//         // given: a list containing "singleton" and a zero‑length array
//         SingletonList<String> list = new SingletonList<>("singleton");
//         String[] supplied = new String[0];
//         // when
//         String[] result = list.toArray(supplied);
//         // then
//         assertNotSame(supplied, result, "A new array should be created when supplied array length is zero");
//         assertEquals(1, result.length, "New array must have length 1");
//         assertEquals("singleton", result[0], "New array's first element must contain the stored value");
//     }

//     @Test
//     void toArray_TypeMismatch_ShouldThrowClassCastException() {
//         // given: a list holding an Integer but a String[] is supplied
//         SingletonList<Integer> list = new SingletonList<>(42);
//         String[] supplied = new String[1];
//         // when / then
//         assertThrows(ClassCastException.class, () -> list.toArray(supplied), "A ClassCastException is expected when the generic types are incompatible");
//     }

//     @Test
//     void toArray_NullArrayArgument_ShouldThrowNullPointerException() {
//         // given: a non‑empty list and a null array argument
//         SingletonList<String> list = new SingletonList<>("elem");
//         String[] nullArray = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> list.toArray(nullArray), "Passing null as the array argument should result in NullPointerException");
//     }

    /**
     * Returns an array containing the element of this list.
     *
     * @param a the array into which the element should be stored, if it is
     *          large enough; otherwise a new array of the same runtime type is
     *          allocated for this purpose.
     * @param <T1> the component type of the supplied array
     * @return an array containing the element of this list
     * @throws NullPointerException if {@code a} is {@code null}
     * @throws ClassCastException   if the stored element cannot be stored in the
     *                              supplied array because of a type mismatch
     */
    @SuppressWarnings("unchecked")
    public <T1> T1[] toArray(T1[] a) {
        if (a == null) {
            throw new NullPointerException("Array argument is null");
        }
        // -----------------------------------------------------------------
        // Empty list – behave like AbstractCollection.toArray(T[])
        // -----------------------------------------------------------------
        if (size() == 0) {
            if (a.length > 0) {
                // leave first slot null, keep rest untouched
                a[0] = null;
            }
            return a;
        }
        // -----------------------------------------------------------------
        // Non‑empty list (exactly one element)
        // -----------------------------------------------------------------
        if (a.length == 0) {
            // Need to allocate a new array of the proper component type.
            T1[] newArray = (T1[]) Array.newInstance(a.getClass().getComponentType(), 1);
            storeElement(newArray, 0);
            return newArray;
        } else {
            // Store the element in the supplied array.
            storeElement(a, 0);
            // If the array is larger than needed, null‑terminate per the contract.
            if (a.length > 1) {
                a[1] = null;
            }
            return a;
        }
    }
}