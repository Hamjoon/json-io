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
import static org.assertj.core.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArgumentHelper_getNumberWithDefault_Test {

    private static Stream<Arguments> nonNullNumberProvider() {
        return Stream.of(Arguments.of(Byte.valueOf((byte) 1)), Arguments.of(Short.valueOf((short) 2)), Arguments.of(Integer.valueOf(3)), Arguments.of(Long.valueOf(4L)), Arguments.of(Float.valueOf(5.5f)), Arguments.of(Double.valueOf(6.6)), Arguments.of(new BigInteger("7")), Arguments.of(new BigDecimal("8.8")));
    }

    private static Stream<Arguments> defaultValueProvider() {
        return Stream.of(Arguments.of(Byte.valueOf((byte) 0)), Arguments.of(Short.valueOf((short) -1)), Arguments.of(Integer.valueOf(42)), Arguments.of(Long.valueOf(123L)), Arguments.of(Float.valueOf(0.0f)), Arguments.of(Double.valueOf(-99.99)), Arguments.of(new BigInteger("-1000")), Arguments.of(new BigDecimal("0.001")), // also test a null default – the method should simply return null
        Arguments.of((Object) null));
    }

    private static Stream<Arguments> nonNumberProvider() {
        return Stream.of(Arguments.of("string"), Arguments.of(true), Arguments.of(new Object()), Arguments.of(new int[] { 1, 2, 3 }));
    }

    private static Stream<Arguments> edgeNumericProvider() {
        return Stream.of(// max int
        Arguments.of(Integer.valueOf(Integer.MAX_VALUE), Integer.valueOf(-1), Integer.valueOf(Integer.MAX_VALUE)), // min int
        Arguments.of(Integer.valueOf(Integer.MIN_VALUE), Integer.valueOf(0), Integer.valueOf(Integer.MIN_VALUE)), // Double.NaN (represented as Double.NaN)
        Arguments.of(Double.NaN, Integer.valueOf(0), Double.NaN), // Double.POSITIVE_INFINITY
        Arguments.of(Double.POSITIVE_INFINITY, Integer.valueOf(-1), Double.POSITIVE_INFINITY));
    }

    private static Stream<Arguments> jsonBasedProvider() {
        return Stream.of(// null object, default 42 -> 42
        Arguments.of(null, Integer.valueOf(42), Integer.valueOf(42)), // both null -> null
        Arguments.of(null, null, null), // non‑null Integer, default 0 -> 123
        Arguments.of(Integer.valueOf(123), Integer.valueOf(0), Integer.valueOf(123)), // non‑null Long, default null -> 9876543210L
        Arguments.of(Long.valueOf(9_876_543_210L), null, Long.valueOf(9_876_543_210L)), // non‑null Double, default different Double -> original Double
        Arguments.of(Double.valueOf(3.14159), Double.valueOf(2.71828), Double.valueOf(3.14159)), // non‑null Float, default null -> original Float
        Arguments.of(Float.valueOf(1.23f), null, Float.valueOf(1.23f)));
    }

    private static Stream<Arguments> nonNumberExceptionProvider() {
        return Stream.of(// from JSON test case: string "not a number"
        Arguments.of("not a number"));
    }

    @ParameterizedTest
    @MethodSource("nonNullNumberProvider")
    void getNumberWithDefault_returnsProvidedNumber(Object input) {
        // given
        Number expected = (Number) input;
        // arbitrary default that should not be returned
        Number defaultValue = -1;
        // when
        Number result = ArgumentHelper.getNumberWithDefault(input, defaultValue);
        // then
        assertThat(result).isSameAs(expected);
    }

    @ParameterizedTest
    @MethodSource("defaultValueProvider")
    void getNumberWithDefault_nullInput_returnsDefault(Number defaultValue) {
        // given
        Object nullInput = null;
        // when
        Number result = ArgumentHelper.getNumberWithDefault(nullInput, defaultValue);
        // then
        assertThat(result).isSameAs(defaultValue);
    }

    @ParameterizedTest
    @MethodSource("nonNumberProvider")
    void getNumberWithDefault_nonNumberInput_throwsClassCastException(Object nonNumber) {
        // given
        Number defaultValue = 0;
        // when / then
        assertThrows(ClassCastException.class, () -> ArgumentHelper.getNumberWithDefault(nonNumber, defaultValue));
    }

    @ParameterizedTest(name = "[{index}] o={0}, def={1}")
    @MethodSource("edgeNumericProvider")
    void getNumberWithDefault_edgeValues(Object o, Number def, Number expected) {
        // when
        Number result = ArgumentHelper.getNumberWithDefault(o, def);
        // then
        // For NaN we need a special equality check because NaN != NaN
        if (expected instanceof Double && ((Double) expected).isNaN()) {
            assertTrue(((Double) result).isNaN(), "Result should be NaN when input is NaN");
        } else {
            assertThat(result).isSameAs(expected);
        }
    }

    @ParameterizedTest(name = "[{index}] o={0}, def={1}")
    @MethodSource("jsonBasedProvider")
    void getNumberWithDefault_jsonBasedScenarios(Object o, Number def, Object expected) {
        // when
        Number result = ArgumentHelper.getNumberWithDefault(o, def);
        // then
        if (expected instanceof Class && ((Class<?>) expected).equals(ClassCastException.class)) {
            // The expectation is an exception – this branch is never reached because the call
            // would have already thrown. The test is expressed as a separate method below.
            org.junit.jupiter.api.Assertions.fail("Expected a ClassCastException but method returned a value.");
        } else {
            // Normal value comparison – handle NaN specially
            if (expected instanceof Double && ((Double) expected).isNaN()) {
                assertTrue(((Double) result).isNaN(), "Result should be NaN for input NaN");
            } else {
                assertThat(result).isEqualTo(expected);
            }
        }
    }

    @ParameterizedTest(name = "[{index}] o={0}")
    @MethodSource("nonNumberExceptionProvider")
    void getNumberWithDefault_nonNumberInput_throwsClassCastException_JSON(Object nonNumber) {
        // given
        Number defaultValue = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> ArgumentHelper.getNumberWithDefault(nonNumber, defaultValue));
    }
}
