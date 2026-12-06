package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Injector_getType_Test {

    /**
     * Helper class that contains fields of every type we want to test.
     */
    private static class Sample {

        // Primitive fields
        public int publicInt;

        // added for private int test
        private int privateInt;

        private boolean privateBoolean;

        public long publicLong;

        private char privateChar;

        // Reference fields
        public String publicString;

        private Integer privateInteger;

        // generic, raw type is List
        public List<String> publicStringList;

        // Array fields
        public int[] intArray;

        private String[] stringArray;

        public double[][] double2DArray;

        // Enum field
//         public TestEnum enumField;

        // Static final field
        public static final Long STATIC_FINAL_LONG = 42L;
    }

    /**
     * Primitive type fields (int, boolean, long, char).
     */
    private static Stream<Arguments> primitiveFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getField("publicInt"), int.class, "public int field"), Arguments.of(Sample.class.getDeclaredField("privateBoolean"), boolean.class, "private boolean field"), Arguments.of(Sample.class.getField("publicLong"), long.class, "public long field"), Arguments.of(Sample.class.getDeclaredField("privateChar"), char.class, "private char field"));
    }

    /**
     * Reference (object) type fields.
     */
    private static Stream<Arguments> referenceFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getField("publicString"), String.class, "public String field"), Arguments.of(Sample.class.getDeclaredField("privateInteger"), Integer.class, "private Integer field"), Arguments.of(Sample.class.getField("publicStringList"), List.class, "generic List<String> field (raw type List)"));
    }

    /**
     * Array type fields.
     */
    private static Stream<Arguments> arrayFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getField("intArray"), int[].class, "int[] field"), Arguments.of(Sample.class.getDeclaredField("stringArray"), String[].class, "String[] field"), Arguments.of(Sample.class.getField("double2DArray"), double[][].class, "double[][] field"));
    }

    /**
     * Enum type field.
     */
//     private static Stream<Arguments> enumFields() throws NoSuchFieldException {
//         return Stream.of(Arguments.of(Sample.class.getField("enumField"), TestEnum.class, "enum field"));
//     }

    /**
     * Static final field.
     */
    private static Stream<Arguments> staticFinalFields() throws NoSuchFieldException {
        return Stream.of(Arguments.of(Sample.class.getDeclaredField("STATIC_FINAL_LONG"), Long.class, "static final Long field"));
    }

    @Test
    void getType_returnsFieldType_forPublicField() throws NoSuchFieldException {
        // GIVEN: a public field of type String
        // public, no need to set accessible
        Field field = Sample.class.getField("publicString");
        Injector injector = Injector.create(field, "uniquePublicString");
        // WHEN: getType() is invoked
        Class<?> result = injector.getType();
        // THEN: the returned type matches the field's declared type
        assertEquals(String.class, result, "Injector.getType() should return the exact type of the reflected field");
    }

    @Test
    void getType_returnsFieldType_forPrivateField() throws NoSuchFieldException {
        // GIVEN: a private field of type int
        Field field = Sample.class.getDeclaredField("privateInt");
        // allow reflective access
        field.setAccessible(true);
        Injector injector = Injector.create(field, "uniquePrivateInt");
        // WHEN: getType() is invoked
        Class<?> result = injector.getType();
        // THEN: the returned type matches the field's declared primitive type
        assertEquals(int.class, result, "Injector.getType() should correctly handle primitive field types");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("primitiveFields")
    void getType_returnsCorrectClass_forPrimitiveFields(Field field, Class<?> expected, String description) throws Exception {
        field.setAccessible(true);
        Injector injector = Injector.create(field, "unique-" + field.getName());
        Class<?> actual = injector.getType();
        assertEquals(expected, actual, () -> "Expected getType() to return " + expected.getName() + " for " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("referenceFields")
    void getType_returnsCorrectClass_forReferenceFields(Field field, Class<?> expected, String description) throws Exception {
        field.setAccessible(true);
        Injector injector = Injector.create(field, "unique-" + field.getName());
        Class<?> actual = injector.getType();
        assertEquals(expected, actual, () -> "Expected getType() to return " + expected.getName() + " for " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("arrayFields")
    void getType_returnsCorrectClass_forArrayFields(Field field, Class<?> expected, String description) throws Exception {
        field.setAccessible(true);
        Injector injector = Injector.create(field, "unique-" + field.getName());
        Class<?> actual = injector.getType();
        assertEquals(expected, actual, () -> "Expected getType() to return " + expected.getName() + " for " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("enumFields")
    void getType_returnsCorrectClass_forEnumField(Field field, Class<?> expected, String description) throws Exception {
        field.setAccessible(true);
        Injector injector = Injector.create(field, "unique-" + field.getName());
        Class<?> actual = injector.getType();
        assertEquals(expected, actual, () -> "Expected getType() to return enum class " + expected.getName() + " for " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("staticFinalFields")
    void getType_returnsCorrectClass_forStaticFinalField(Field field, Class<?> expected, String description) throws Exception {
        field.setAccessible(true);
        Injector injector = Injector.create(field, "unique-" + field.getName());
        Class<?> actual = injector.getType();
        assertEquals(expected, actual, () -> "Expected getType() to return " + expected.getName() + " for " + description);
    }

    @Test
    void getType_throws_NullPointerException_whenFieldIsNull() throws Exception {
        // Create a normal Injector first (using any valid field)
        Field dummy = Sample.class.getField("publicString");
        Injector injector = Injector.create(dummy, "dummy");
        // Use reflection to set the private 'field' member to null, bypassing any validation.
        Field internalField = Injector.class.getDeclaredField("field");
        internalField.setAccessible(true);
        internalField.set(injector, null);
        // Verify that invoking getType() now throws NPE.
        assertThrows(NullPointerException.class, injector::getType, "Injector.getType() should throw NullPointerException when the underlying Field is null");
    }
}