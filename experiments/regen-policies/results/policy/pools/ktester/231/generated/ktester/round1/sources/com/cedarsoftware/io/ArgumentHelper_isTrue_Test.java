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
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArgumentHelper_isTrue_Test {

    private static Stream<Arguments> truthyValues() {
        return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of("true"), Arguments.of("TrUe"), Arguments.of(Long.valueOf(1)), Arguments.of(Integer.valueOf(42)), Arguments.of(BigInteger.valueOf(7)), Arguments.of(Byte.valueOf((byte) 1)), Arguments.of(Double.valueOf(1.0)), Arguments.of(new BigDecimal("1.5")), Arguments.of(1.1d), Arguments.of(2.3f), Arguments.of(Short.valueOf((short) 5)), Arguments.of((short) 9), Arguments.of(1), Arguments.of(1L), Arguments.of(Integer.MAX_VALUE), Arguments.of(Byte.valueOf((byte) 127)));
    }

    private static Stream<Arguments> falsyValues() {
        return Stream.of(Arguments.of(Boolean.FALSE), Arguments.of("false"), Arguments.of("anyOtherString"), Arguments.of(Long.valueOf(0)), Arguments.of(Integer.valueOf(0)), Arguments.of(BigInteger.valueOf(0)), Arguments.of(Byte.valueOf((byte) 0)), Arguments.of(Double.valueOf(0.0)), Arguments.of(new BigDecimal("0.0")), Arguments.of(0.0d), Arguments.of(0.0f), Arguments.of(Short.valueOf((short) 0)), Arguments.of((short) 0), Arguments.of(0), Arguments.of(0L), Arguments.of(Byte.valueOf((byte) 0)), // null is not an instance of any supported type → false
        Arguments.of(null));
    }

    private static Stream<Arguments> booleanHandlingCases() {
        return Stream.of(// Boolean.TRUE → true
        Arguments.of(Boolean.TRUE, true), // Boolean.FALSE → false
        Arguments.of(Boolean.FALSE, false));
    }

    private static Stream<Arguments> stringHandlingCases() {
        return Stream.of(// lower‑case literal "true"
        Arguments.of("true", true), // upper‑case literal "TRUE"
        Arguments.of("TRUE", true), // mixed‑case literal "TrUe"
        Arguments.of("TrUe", true), // literal "false" (any case) → false
        Arguments.of("false", false), // non‑boolean string like "yes" → false
        Arguments.of("yes", false), // empty string → false
        Arguments.of("", false), // string with surrounding whitespace is not trimmed → false
        Arguments.of(" true ", false));
    }

    /* --------------------------------------------------------------------- *
     *  Truthy values – should cause isTrue to return true
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("truthyValues")
    void isTrue_returnsTrue_forTruthyValues(Object input) {
        // given – the input is supplied by the method source
        // when
        boolean result = ArgumentHelper.isTrue(input);
        // then
        assertThat(result).isTrue();
    }

    /* --------------------------------------------------------------------- *
     *  Falsy values – should cause isTrue to return false
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("falsyValues")
    void isTrue_returnsFalse_forFalsyValues(Object input) {
        // given – the input is supplied by the method source
        // when
        boolean result = ArgumentHelper.isTrue(input);
        // then
        assertThat(result).isFalse();
    }

    /* --------------------------------------------------------------------- *
     *  Boolean handling – explicit test group from JSON definition
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Boolean ''{0}'' → expected {1}")
    @MethodSource("booleanHandlingCases")
    void isTrue_booleanHandling(Object input, boolean expected) {
        // when
        boolean actual = ArgumentHelper.isTrue(input);
        // then
        assertThat(actual).isEqualTo(expected);
    }

    /* --------------------------------------------------------------------- *
     *  String handling – explicit test group from JSON definition
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] String ''{0}'' → expected {1}")
    @MethodSource("stringHandlingCases")
    void isTrue_stringHandling(Object input, boolean expected) {
        // when
        boolean actual = ArgumentHelper.isTrue(input);
        // then
        assertThat(actual).isEqualTo(expected);
    }
}
