package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;

class ArgumentHelper_getNumberWithDefault_Test {

    private static Stream<Arguments> numberWithDefaultValues() {
        return Stream.of(Arguments.of(null, 42, 42), Arguments.of(Integer.valueOf(5), 9, Integer.valueOf(5)), Arguments.of(3.14d, 0, 3.14d));
    }

    private static Stream<Arguments> successfulNumberValues() {
        return Stream.of(// null first argument → default is returned (including null default)
        Arguments.of(null, 42, 42), Arguments.of(null, null, null), // Various Number subclasses – the first argument wins over the default
        Arguments.of(Integer.valueOf(7), 99, Integer.valueOf(7)), Arguments.of(Long.valueOf(1234567890123L), 0L, Long.valueOf(1234567890123L)), Arguments.of(Float.valueOf(2.5f), 10, Float.valueOf(2.5f)), Arguments.of(Short.valueOf((short) 5), 100, Short.valueOf((short) 5)), Arguments.of(Byte.valueOf((byte) -3), 0, Byte.valueOf((byte) -3)), // Double edge cases
        Arguments.of(Double.NaN, 1, Double.NaN), Arguments.of(Double.POSITIVE_INFINITY, 0, Double.POSITIVE_INFINITY), Arguments.of(Float.NEGATIVE_INFINITY, 0, Float.NEGATIVE_INFINITY), // Zero value with null default
        Arguments.of(Integer.valueOf(0), null, Integer.valueOf(0)), // BigDecimal and BigInteger instances (created from the string representations in the JSON)
        Arguments.of(new BigDecimal("123.456"), 0, new BigDecimal("123.456")), Arguments.of(new BigInteger("9876543210"), 0, new BigInteger("9876543210")), // Default is a BigDecimal (string "5.5" turned into a BigDecimal)
        Arguments.of(null, new BigDecimal("5.5"), new BigDecimal("5.5")));
    }

    private static Stream<Arguments> nonNumberValues() {
        return Stream.of(// Plain String – not a Number
        Arguments.of("foo", 5), // AtomicInteger does not extend Number
        Arguments.of(new java.util.concurrent.atomic.AtomicInteger(10), 5));
    }

    @ParameterizedTest
    @MethodSource("numberWithDefaultValues")
    void getNumberWithDefault_validInput_returnsExpected(Object input, Number def, Number expected) {
        // Act
        Number actual = ArgumentHelper.getNumberWithDefault(input, def);
        // Assert – use assertEquals for Number objects; JUnit handles the equals contract for boxed types.
        assertEquals(expected, actual);
    }

    @Test
    void getNumberWithDefault_nonNumber_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> ArgumentHelper.getNumberWithDefault("foo", 1));
    }
}
