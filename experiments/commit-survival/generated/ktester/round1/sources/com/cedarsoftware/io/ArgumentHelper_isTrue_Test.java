package com.cedarsoftware.io;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are used, but kept to match the template
@ExtendWith(MockitoExtension.class)
class ArgumentHelper_isTrue_Test {

    private static Stream<Arguments> argumentHelperTrueValues() {
        return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of("true"), Arguments.of(Long.valueOf(999)), Arguments.of(Integer.valueOf(5)), Arguments.of(BigInteger.valueOf(1)), Arguments.of(Byte.valueOf("1", 10)), Arguments.of(Double.valueOf(1.0)), Arguments.of(new BigDecimal("1.9")), Arguments.of(1.1d), Arguments.of(1.9f), Arguments.of(Short.valueOf((short) 1)), Arguments.of((short) 1), Arguments.of(1), Arguments.of(1L), Arguments.of(Integer.MAX_VALUE), Arguments.of(Byte.valueOf((byte) 1)));
    }

    private static Stream<Arguments> argumentHelperFalseValues() {
        return Stream.of(Arguments.of(Boolean.FALSE), Arguments.of("false"), Arguments.of("foo"), Arguments.of(Long.valueOf(0)), Arguments.of(Integer.valueOf(0)), Arguments.of((byte) 0), Arguments.of(Double.valueOf(0)), Arguments.of(BigInteger.valueOf(0)), Arguments.of(new BigDecimal("0.0")), Arguments.of(0.0d), Arguments.of(0.0f), // an arbitrary non‑truthy object
        Arguments.of(new ArgumentHelper_isTrue_Test()), Arguments.of(Short.valueOf((short) 0)), Arguments.of((short) 0), Arguments.of(0), Arguments.of(0L), Arguments.of(Byte.valueOf((byte) 0)));
    }

    private static Stream<Arguments> booleanCases() {
        return Stream.of(Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false));
    }

    private static Stream<Arguments> stringCases() {
        return Stream.of(// lower‑case
        Arguments.of("true", true), // upper‑case
        Arguments.of("TRUE", true), // mixed case
        Arguments.of("TrUe", true), // explicit false
        Arguments.of("false", false), // arbitrary non‑true string
        Arguments.of("yes", false), // empty string
        Arguments.of("", false), // whitespace‑padded string
        Arguments.of(" true ", false));
    }

    private static Stream<Arguments> numberCases() {
        return Stream.of(// positive int
        Arguments.of(Integer.valueOf(1), true), // negative int
        Arguments.of(Integer.valueOf(-1), true), // zero int
        Arguments.of(Integer.valueOf(0), false), // large long
        Arguments.of(Long.valueOf(1234567890123L), true), // 0.5 → intValue 0
        Arguments.of(Double.valueOf(0.5), false), // -0.5 → intValue 0
        Arguments.of(Double.valueOf(-0.5), false), // 2.9 → intValue 2
        Arguments.of(Double.valueOf(2.9), true), // BigInteger zero
        Arguments.of(BigInteger.ZERO, false), // BigInteger one
        Arguments.of(BigInteger.ONE, true), // BigDecimal zero
        Arguments.of(BigDecimal.ZERO, false), // BigDecimal one
        Arguments.of(BigDecimal.ONE, true));
    }

    private static Stream<Arguments> otherCases() {
        return Stream.of(// null input
        Arguments.of(null, false), // plain Object
        Arguments.of(new Object(), false), // array
        Arguments.of(new int[] { 1, 2 }, false), // empty collection
        Arguments.of(new ArrayList<>(), false));
    }

    @ParameterizedTest
    @MethodSource("argumentHelperTrueValues")
    void argumentHelper_truthyValues_returnTrue(Object input) {
        assertTrue(ArgumentHelper.isTrue(input));
    }

    @ParameterizedTest
    @MethodSource("argumentHelperFalseValues")
    void argumentHelper_nonTruthyValues_returnFalse(Object input) {
        assertFalse(ArgumentHelper.isTrue(input));
    }

    /**
     * Boolean specific cases.
     */
    @ParameterizedTest(name = "[{index}] Boolean {0} → {1}")
    @MethodSource("booleanCases")
    void argumentHelper_booleanCases(Object input, boolean expected) {
        assertEquals(expected, ArgumentHelper.isTrue(input));
    }

    /**
     * String specific cases, covering case‑insensitivity and edge strings.
     */
    @ParameterizedTest(name = "[{index}] String \"{0}\" → {1}")
    @MethodSource("stringCases")
    void argumentHelper_stringCases(Object input, boolean expected) {
        assertEquals(expected, ArgumentHelper.isTrue(input));
    }

    /**
     * Number specific cases, including primitives, wrappers, BigInteger/BigDecimal,
     *  and the subtle behaviour of floating‑point values whose {@code intValue()}
     *  truncates to zero.
     */
    @ParameterizedTest(name = "[{index}] Number {0} ({1}) → {2}")
    @MethodSource("numberCases")
    void argumentHelper_numberCases(Object input, boolean expected) {
        assertEquals(expected, ArgumentHelper.isTrue(input));
    }

    /**
     * Other types (null, arbitrary objects, arrays, collections) that should be false.
     */
    @ParameterizedTest(name = "[{index}] Other {0} → {1}")
    @MethodSource("otherCases")
    void argumentHelper_otherCases(Object input, boolean expected) {
        assertEquals(expected, ArgumentHelper.isTrue(input));
    }
}
