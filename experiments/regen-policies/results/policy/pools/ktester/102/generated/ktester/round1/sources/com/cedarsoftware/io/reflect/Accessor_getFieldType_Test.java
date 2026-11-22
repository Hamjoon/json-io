package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Accessor_getFieldType_Test {

    /**
     * Simple holder class used only for reflection in the tests.
     */
    private static class Dummy {

        public int publicInt;

        private String privateString;

        public boolean publicBool;

        public double publicDouble;

        public String publicString;

        public Integer publicInteger;

        // raw List, no generics
        public List rawList;
    }

    private static Stream<Arguments> primitiveFieldProvider() {
        return Stream.of(Arguments.of("publicInt", int.class), Arguments.of("publicBool", boolean.class), Arguments.of("publicDouble", double.class));
    }

    private static Stream<Arguments> referenceFieldProvider() {
        return Stream.of(Arguments.of("privateString", String.class), Arguments.of("publicString", String.class), Arguments.of("publicInteger", Integer.class), // raw List -> List.class
        Arguments.of("rawList", List.class));
    }

    @Test
    void getFieldType_returnsPrimitiveIntType_forPublicIntField() throws NoSuchFieldException {
        // given
        Field field = Dummy.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");
        // when
        Class<?> fieldType = accessor.getFieldType();
        // then
        assertEquals(int.class, fieldType, "The field type should be int.class for the publicInt field");
    }

    @Test
    void getFieldType_returnsStringType_forPrivateStringField() throws NoSuchFieldException {
        // given
        Field field = Dummy.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateString");
        // when
        Class<?> fieldType = accessor.getFieldType();
        // then
        assertEquals(String.class, fieldType, "The field type should be String.class for the privateString field");
    }

    /* --------------------------------------------------------------------- *
     *  Primitive type tests – parameterised for reuse and readability.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} field should return {1}")
    @MethodSource("primitiveFieldProvider")
    void getFieldType_returnsPrimitiveTypes(String fieldName, Class<?> expectedType) throws NoSuchFieldException {
        // given
        Field field = Dummy.class.getDeclaredField(fieldName);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        // when
        Class<?> actualType = accessor.getFieldType();
        // then
        assertEquals(expectedType, actualType, () -> "Expected field type of " + fieldName + " to be " + expectedType.getName());
    }

    /* --------------------------------------------------------------------- *
     *  Reference type tests – also parameterised.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0} field should return {1}")
    @MethodSource("referenceFieldProvider")
    void getFieldType_returnsReferenceTypes(String fieldName, Class<?> expectedType) throws NoSuchFieldException {
        // given
        Field field = Dummy.class.getDeclaredField(fieldName);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        // when
        Class<?> actualType = accessor.getFieldType();
        // then
        assertEquals(expectedType, actualType, () -> "Expected field type of " + fieldName + " to be " + expectedType.getName());
    }

    /* --------------------------------------------------------------------- *
     *  Null‑field test – verifies that a NullPointerException is thrown when
     *  the internal Field reference is null.
     * --------------------------------------------------------------------- */
    @Test
    void getFieldType_throwsNullPointerException_whenFieldIsNull() {
        // given: create an Accessor with a null Field (factory accepts null)
        Accessor accessor = Accessor.createFieldAccessor(null, "uniqueNullField");
        // when / then: calling getFieldType() must throw NPE
        assertThrows(NullPointerException.class, accessor::getFieldType, "Calling getFieldType() on an Accessor created with a null Field should throw NullPointerException");
    }
}
