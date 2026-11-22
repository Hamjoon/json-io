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
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class ArgumentHelper_getNumberWithDefault_Test {

    private static Stream<Arguments> provideNumbersAndDefaults() {
        return Stream.of(// null input → default is returned (including null default)
        Arguments.of(null, Integer.valueOf(5), Integer.valueOf(5)), Arguments.of(null, null, null), // Various Number implementations
        Arguments.of(Integer.valueOf(10), Long.valueOf(99L), Integer.valueOf(10)), Arguments.of(Long.valueOf(123L), Integer.valueOf(0), Long.valueOf(123L)), Arguments.of(Short.valueOf((short) 7), Byte.valueOf((byte) 1), Short.valueOf((short) 7)), Arguments.of(Byte.valueOf((byte) 2), Short.valueOf((short) 3), Byte.valueOf((byte) 2)), Arguments.of(Double.valueOf(2.5), Double.valueOf(0.0), Double.valueOf(2.5)), Arguments.of(Float.valueOf(3.14f), Float.valueOf(0.0f), Float.valueOf(3.14f)), Arguments.of(BigInteger.valueOf(42), BigInteger.ONE, BigInteger.valueOf(42)), Arguments.of(new BigDecimal("9.99"), BigDecimal.ZERO, new BigDecimal("9.99")), // Boundary and special numeric values
        // zero integer
        Arguments.of(Integer.valueOf(0), Integer.valueOf(5), Integer.valueOf(0)), // negative zero double
        Arguments.of(Double.valueOf(-0.0), Double.valueOf(1.0), Double.valueOf(-0.0)), // max byte value as Integer
        Arguments.of(Integer.valueOf(127), Integer.valueOf(999), Integer.valueOf(127)), // min byte value as Integer
        Arguments.of(Integer.valueOf(-128), Integer.valueOf(0), Integer.valueOf(-128)));
    }

    private static Stream<Arguments> provideInvalidInputs() {
        return Stream.of(Arguments.of("not a number", Integer.valueOf(1)), Arguments.of(Boolean.TRUE, Integer.valueOf(2)), Arguments.of(new Object(), Integer.valueOf(3)), // Additional non‑Number types
        // array
        Arguments.of(new int[] { 1, 2, 3 }, Integer.valueOf(5)), // java.util.Date
        Arguments.of(new Date(), Integer.valueOf(0)), // Character
        Arguments.of(Character.valueOf('c'), Integer.valueOf(1)));
    }

    /**
     * Verify that the method returns the supplied default when the first argument is {@code null},
     * and returns the original {@link Number} otherwise.
     */
    @ParameterizedTest
    @MethodSource("provideNumbersAndDefaults")
    void getNumberWithDefault_returnsExpected(Object input, Number def, Number expected) {
        Number result = ArgumentHelper.getNumberWithDefault(input, def);
        assertThat(result).isEqualTo(expected);
    }

    /**
     * The method casts the first argument to {@link Number}. Supplying a non‑Number object should
     * result in a {@link ClassCastException}.
     */
    @ParameterizedTest
    @MethodSource("provideInvalidInputs")
    void getNumberWithDefault_invalidInput_throwsClassCastException(Object invalidInput, Number def) {
        assertThrows(ClassCastException.class, () -> ArgumentHelper.getNumberWithDefault(invalidInput, def));
    }
}
