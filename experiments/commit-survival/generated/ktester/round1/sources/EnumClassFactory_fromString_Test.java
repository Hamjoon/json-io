package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_fromString_Test {

    /**
     * The class under test.
     */
    private EnumClassFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        factory = new EnumClassFactory();
    }

//     private static Stream<Arguments> normalOperationProvider() {
//         return Stream.of(Arguments.of("Color.GREEN should be returned for enum class Color and name \"GREEN\"", Color.class, "GREEN", Color.GREEN), Arguments.of("MyEnum.FIRST should be returned for enum class MyEnum and name \"FIRST\"", MyEnum.class, "FIRST", MyEnum.FIRST));
//     }

//     @Test
//     void fromString_returnsCorrectEnumConstant() {
//         // GIVEN
//         Class<?> enumClass = Color.class;
//         String enumName = "GREEN";
//         // WHEN
//         Enum<?> result = factory.fromString(enumClass, enumName);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertEquals(Color.GREEN, result, "Enum constant should match the supplied name");
//     }

//     @Test
//     void fromString_isCaseSensitive() {
//         // GIVEN
//         Class<?> enumClass = Color.class;
//         // wrong case
//         String enumName = "green";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> factory.fromString(enumClass, enumName), "Enum.valueOf is case‑sensitive and should throw IllegalArgumentException for mismatched case");
//     }

//     @Test
//     void fromString_throwsWhenNameIsNotAnEnumConstant() {
//         // GIVEN
//         Class<?> enumClass = Color.class;
//         String unknownName = "YELLOW";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> factory.fromString(enumClass, unknownName), "Should throw IllegalArgumentException for an unknown enum constant");
//     }

    @Test
    void fromString_throwsWhenClassIsNotAnEnum() {
        // GIVEN
        Class<?> notEnum = String.class;
        String anyName = "ANY";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.fromString(notEnum, anyName), "Passing a non‑enum class should result in a ClassCastException from the cast inside fromString");
    }

    /* -------------------------------------------------------------
     *  Normal operation – valid enum class and constant name.
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("normalOperationProvider")
//     void fromString_normalOperation(String description, Class<?> enumClass, String name, Enum<?> expected) {
//         // WHEN
//         Enum<?> result = factory.fromString(enumClass, name);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         assertEquals(expected, result, description);
//     }

    /* -------------------------------------------------------------
     *  Null arguments – the JDK throws NullPointerException.
     * ------------------------------------------------------------- */
    @Test
    void fromString_nullClass_throwsNPE() {
        // GIVEN
        Class<?> nullClass = null;
        String anyName = "ANY";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.fromString(nullClass, anyName), "Passing a null class should result in NullPointerException");
    }

//     @Test
//     void fromString_nullString_throwsNPE() {
//         // GIVEN
//         Class<?> enumClass = MyEnum.class;
//         String nullName = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factory.fromString(enumClass, nullName), "Passing a null string should result in NullPointerException");
//     }

    /* -------------------------------------------------------------
     *  Invalid usage – non‑enum class, unknown constant, empty name.
     * ------------------------------------------------------------- */
    @Test
    void fromString_nonEnumClass_throwsIllegalArgumentException() {
        // GIVEN
        Class<?> notEnum = String.class;
        String anyName = "ANY";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.fromString(notEnum, anyName), "Enum.valueOf should throw IllegalArgumentException when the supplied class is not an enum");
    }

//     @Test
//     void fromString_unknownConstant_throwsIllegalArgumentException() {
//         // GIVEN
//         Class<?> enumClass = MyEnum.class;
//         String unknown = "NON_EXISTENT";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> factory.fromString(enumClass, unknown), "Enum.valueOf should throw IllegalArgumentException for an unknown constant name");
//     }

//     @Test
//     void fromString_emptyConstantName_throwsIllegalArgumentException() {
//         // GIVEN
//         Class<?> enumClass = MyEnum.class;
//         String empty = "";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> factory.fromString(enumClass, empty), "Enum.valueOf should throw IllegalArgumentException for an empty constant name");
//     }
}