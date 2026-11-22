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
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArgumentHelper_isTrue_Test {

    private static Stream<Arguments> truthyValues() {
        return Stream.of(// Boolean
        Arguments.of(Boolean.TRUE), // String (case‑insensitive)
        Arguments.of("true"), Arguments.of("TRUE"), Arguments.of("TrUe"), // Numbers – any non‑zero value should be truthy
        Arguments.of(Long.valueOf(999)), Arguments.of(Integer.valueOf(5)), Arguments.of(BigInteger.valueOf(1)), Arguments.of(Byte.valueOf("1", 10)), Arguments.of(Double.valueOf(1.0)), Arguments.of(new BigDecimal("1.9")), Arguments.of(1.1d), Arguments.of(1.9f), Arguments.of(Short.valueOf((short) 1)), Arguments.of((short) 1), Arguments.of(1), Arguments.of(1L), Arguments.of(Integer.MAX_VALUE), Arguments.of(Byte.valueOf((byte) 1)));
    }

    private static Stream<Arguments> falsyValues() {
        return Stream.of(// Boolean false
        Arguments.of(Boolean.FALSE), // Strings that are not exactly "true" (case‑insensitive)
        Arguments.of("false"), Arguments.of("foo"), Arguments.of(""), // surrounding whitespace – not a match
        Arguments.of(" true "), // Numbers – zero is falsy
        Arguments.of(Long.valueOf(0)), Arguments.of(Integer.valueOf(0)), Arguments.of((byte) 0), Arguments.of(Double.valueOf(0)), Arguments.of(BigInteger.valueOf(0)), Arguments.of(new BigDecimal("0.0")), Arguments.of(0.0d), Arguments.of(0.0f), Arguments.of(Short.valueOf((short) 0)), Arguments.of((short) 0), Arguments.of(0), Arguments.of(0L), Arguments.of(Byte.valueOf((byte) 0)), // Any other object type – should be treated as falsy
        Arguments.of(new ArgumentHelper_isTrue_Test()));
    }

    private static Stream<Arguments> booleanInputs() {
        return Stream.of(// true → true
        Arguments.of(Boolean.TRUE, true), // false → false
        Arguments.of(Boolean.FALSE, false), // null (not a Boolean) → false
        Arguments.of(null, false));
    }

    private static Stream<Arguments> stringInputs() {
        return Stream.of(// Various case permutations of "true"
        Arguments.of("true", true), Arguments.of("TRUE", true), Arguments.of("TrUe", true), // Non‑true literals
        Arguments.of("false", false), Arguments.of("yes", false), Arguments.of("", false), // Whitespace surrounding "true" – should be false because the method does not trim
        Arguments.of(" true ", false));
    }

    /* -------------------------------------------------------------
     *  Truthy values – isTrue should return true
     * ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("truthyValues")
    void argumentHelper_truthyValues_returnTrue(Object input) {
        // The method under test is pure static; no mocking required.
        assertThat(ArgumentHelper.isTrue(input)).isTrue();
    }

    /* -------------------------------------------------------------
     *  Falsy values – isTrue should return false
     * ------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("falsyValues")
    void argumentHelper_falsyValues_returnFalse(Object input) {
        assertThat(ArgumentHelper.isTrue(input)).isFalse();
    }

    /* -------------------------------------------------------------
     *  Explicit Boolean group from the supplied JSON
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "Boolean input ''{0}'' → expected {1}")
    @MethodSource("booleanInputs")
    void argumentHelper_booleanInputs_returnExpected(Object setting, boolean expected) {
        // Directly assert the expected outcome for each Boolean / null case.
        assertThat(ArgumentHelper.isTrue(setting)).isEqualTo(expected);
    }

    /* -------------------------------------------------------------
     *  Explicit String group from the supplied JSON
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "String input ''{0}'' → expected {1}")
    @MethodSource("stringInputs")
    void argumentHelper_stringInputs_returnExpected(Object setting, boolean expected) {
        assertThat(ArgumentHelper.isTrue(setting)).isEqualTo(expected);
    }
}
