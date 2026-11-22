package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_indexOfSmallestValue_Test {

    static Stream<Arguments> nullOrEmptyProvider() {
        return Stream.of(Arguments.of("When the input array is null the method should return -1.", null, -1), Arguments.of("When the input array is empty the method should return -1.", new int[0], -1));
    }

    static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of("A single positive element should be identified as the smallest; index 0 is returned.", new int[] { 5 }, 0), Arguments.of("Zero is a valid non‑negative value; the only element is returned.", new int[] { 0 }, 0), Arguments.of("A single negative element is ignored by the > -1 check, resulting in -1.", new int[] { -3 }, -1));
    }

    @Test
    void testNullArrayReturnsMinusOne() {
        int[] array = null;
        int result = MetaUtils.indexOfSmallestValue(array);
        assertEquals(-1, result, "Null array should return -1");
    }

    @Test
    void testEmptyArrayReturnsMinusOne() {
        int[] array = new int[0];
        int result = MetaUtils.indexOfSmallestValue(array);
        assertEquals(-1, result, "Empty array should return -1");
    }

    @Test
    void testSinglePositiveElement() {
        int[] array = { 5 };
        int result = MetaUtils.indexOfSmallestValue(array);
        assertEquals(0, result, "Single positive element should be at index 0");
    }

    @Test
    void testMultipleElementsFindsSmallestPositive() {
        int[] array = { 10, 3, 7, 2, 9 };
        int result = MetaUtils.indexOfSmallestValue(array);
        assertEquals(3, result, "Smallest positive value (2) is at index 3");
    }

    @Test
    void testArrayWithNegativeValuesIgnored() {
        int[] array = { 8, -5, 3, -2, 1 };
        int result = MetaUtils.indexOfSmallestValue(array);
        // Negative values are ignored, smallest positive is 1 at index 4
        assertEquals(4, result, "Negative values should be ignored; smallest positive is at index 4");
    }

    @Test
    void testArrayWithZerosAndPositives() {
        int[] array = { 0, 4, 0, 2 };
        int result = MetaUtils.indexOfSmallestValue(array);
        // 0 is allowed because condition is > -1
        // First 0 at index 0 is the smallest
        assertEquals(0, result, "Zero is the smallest non‑negative value and should be returned");
    }

    @Test
    void testArrayWithAllNegativesReturnsMinusOne() {
        int[] array = { -3, -1, -7, -4 };
        int result = MetaUtils.indexOfSmallestValue(array);
        assertEquals(-1, result, "All negative values should result in -1");
    }

    @Test
    void testArrayWithDuplicateSmallestValues() {
        int[] array = { 5, 2, 9, 2, 7 };
        int result = MetaUtils.indexOfSmallestValue(array);
        // First occurrence of the smallest positive value (2) is at index 1
        assertEquals(1, result, "First occurrence of the smallest value should be returned");
    }

    /**
     * Tests the behaviour when the input array is {@code null} or empty.
     *
     * <p>According to the method contract a return value of {@code -1}
     * indicates that there is no valid smallest element.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullOrEmptyProvider")
    void testNullOrEmptyInput(String description, int[] array, int expected) {
        int result = MetaUtils.indexOfSmallestValue(array);
        assertEquals(expected, result, description);
    }

    /**
     * Tests single‑element arrays, covering positive, zero and negative values.
     *
     * <p>The method only considers values {@code > -1}; therefore a single
     * negative element results in {@code -1}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("singleElementProvider")
    void testSingleElementArray(String description, int[] array, int expected) {
        int result = MetaUtils.indexOfSmallestValue(array);
        assertEquals(expected, result, description);
    }
}