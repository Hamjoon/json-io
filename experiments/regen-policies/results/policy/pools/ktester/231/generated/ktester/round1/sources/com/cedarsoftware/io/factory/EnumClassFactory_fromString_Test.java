package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_fromString_Test {

    private EnumClassFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        factory = new EnumClassFactory();
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(// Valid enum conversion cases
//         Arguments.of(Color.class, "RED", Color.RED), Arguments.of(Day.class, "MONDAY", Day.MONDAY));
//     }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(// Case‑sensitivity: lower‑case should fail
//         Arguments.of(Color.class, "blue", IllegalArgumentException.class), // Invalid enum name
//         Arguments.of(Color.class, "PURPLE", IllegalArgumentException.class), // Whitespace handling – Enum.valueOf does not trim
//         Arguments.of(Day.class, "", IllegalArgumentException.class), Arguments.of(Color.class, " RED", IllegalArgumentException.class), Arguments.of(Color.class, "RED ", IllegalArgumentException.class), // Null arguments handling
//         Arguments.of(null, "RED", NullPointerException.class), Arguments.of(Color.class, null, NullPointerException.class), Arguments.of(null, null, NullPointerException.class), // Non‑enum class argument – casting to Class<Enum> fails
//         Arguments.of(String.class, "ANY", ClassCastException.class));
//     }

//     @Test
//     void fromString_returnsCorrectEnumConstant_whenNameIsValid() {
//         // given
//         Class<?> enumClass = SampleEnum.class;
//         String enumName = "SECOND";
//         // when
//         Enum result = factory.fromString(enumClass, enumName);
//         // then
//         assertNotNull(result);
//         assertTrue(result instanceof SampleEnum);
//         assertEquals(SampleEnum.SECOND, result);
//     }

//     @Test
//     void fromString_throwsIllegalArgumentException_whenNameIsInvalid() {
//         // given
//         Class<?> enumClass = SampleEnum.class;
//         String invalidName = "NON_EXISTENT";
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> factory.fromString(enumClass, invalidName));
//     }

    @Test
    void fromString_throwsNullPointerException_whenEnumClassIsNull() {
        // given
        String enumName = "FIRST";
        // when / then
        assertThrows(NullPointerException.class, () -> factory.fromString(null, enumName));
    }

//     @Test
//     void fromString_throwsNullPointerException_whenEnumNameIsNull() {
//         // given
//         Class<?> enumClass = SampleEnum.class;
//         // when / then
//         assertThrows(NullPointerException.class, () -> factory.fromString(enumClass, null));
//     }

    @ParameterizedTest(name = "[{index}] {0}.fromString({1}) => {2}")
    @MethodSource("successfulConversionProvider")
    void fromString_successfulConversion(Class<?> enumClass, String enumName, Enum expected) {
        // when
        Enum result = factory.fromString(enumClass, enumName);
        // then
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0}.fromString({1}) throws {2}")
    @MethodSource("exceptionConversionProvider")
    void fromString_expectedException(Class<?> enumClass, String enumName, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> factory.fromString(enumClass, enumName));
    }
}