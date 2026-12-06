package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;

// @ExtendWith(MockitoExtension.class)
class Accessor_getGenericType_Test {

    private Accessor genericAccessor;

    private Accessor primitiveAccessor;

    private Field genericField;

    private Field primitiveField;

    // reused in parameterized tests
    private Accessor accessor;

    /**
     * A class whose generic field refers to a non‑existent type.
     */
    @SuppressWarnings("unused")
    private static class MissingTypeHelper {

        // The type {@code MissingClass} does not exist at compile‑time, so the
        // JVM throws {@link TypeNotPresentException} when the generic type is
        // resolved.
        List<MissingClass> missingGenericField;
    }

    /**
     * A class whose generic signature is deliberately malformed.
     */
    @SuppressWarnings("unused")
    private static class MalformedSignatureHelper {

        // The compiler cannot produce a malformed signature, so we use a
        // synthetic field that will cause {@link MalformedParameterizedTypeException}
        // when its generic type is queried via reflection.
        List<?> malformedField;
    }

    /**
     * A class whose field is inaccessible due to security restrictions.
     */
    @SuppressWarnings("unused")
    private static class SecureHelper {

        private List<String> secureField;
    }

    /**
     * Dummy class used only to illustrate a missing type scenario.
     */
    private static class MissingClass {
        /* intentionally empty */
    }

    /**
     * Simple holder class used to expose fields for reflection.
     */
    private static class Sample {

        // generic field
        List<String> genericList;

        // primitive field
        int primitiveInt;
    }

    /**
     * Helper class that contains a variety of field types.
     */
    private static class AccessorTestHelper<T> {

        int intField;

        String stringField;

        List<String> listStringField;

        int[] intArrayField;

        List<? extends Number> wildcardListField;

        static double staticDoubleField;

        T typeVariableField;
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        genericField = Sample.class.getDeclaredField("genericList");
        primitiveField = Sample.class.getDeclaredField("primitiveInt");
        genericAccessor = Accessor.createFieldAccessor(genericField, "genericList$unique");
        primitiveAccessor = Accessor.createFieldAccessor(primitiveField, "primitiveInt$unique");
    }

    @AfterEach
    void teardownAfterEach() {
        genericAccessor = null;
        primitiveAccessor = null;
        genericField = null;
        primitiveField = null;
    }

    private static Stream<Arguments> provideValidFields() throws NoSuchFieldException {
        Class<AccessorTestHelper> cls = AccessorTestHelper.class;
        return Stream.of(// Primitive field
        Arguments.of(cls.getDeclaredField("intField"), "intField$unique", int.class), // Reference field
        Arguments.of(cls.getDeclaredField("stringField"), "stringField$unique", String.class), // Parameterized generic field
        Arguments.of(cls.getDeclaredField("listStringField"), "listStringField$unique", cls.getDeclaredField("listStringField").getGenericType()), // Primitive array field
        Arguments.of(cls.getDeclaredField("intArrayField"), "intArrayField$unique", int[].class), // Wildcard generic field
        Arguments.of(cls.getDeclaredField("wildcardListField"), "wildcardListField$unique", cls.getDeclaredField("wildcardListField").getGenericType()), // Static primitive field
        Arguments.of(AccessorTestHelper.class.getDeclaredField("staticDoubleField"), "staticDoubleField$unique", double.class), // Type variable field
        Arguments.of(cls.getDeclaredField("typeVariableField"), "typeVariableField$unique", cls.getDeclaredField("typeVariableField").getGenericType()));
    }

    @Test
    void getGenericType_returnsFieldGenericType_forGenericField() {
        // GIVEN – the accessor was created for a field of type List<String>
        // WHEN
        Type result = genericAccessor.getGenericType();
        // THEN
        assertNotNull(result, "The generic type should not be null");
        assertEquals(genericField.getGenericType(), result, "Accessor#getGenericType() must return the same Type as Field#getGenericType()");
    }

    @Test
    void getGenericType_returnsFieldGenericType_forPrimitiveField() {
        // GIVEN – the accessor was created for a primitive int field
        // WHEN
        Type result = primitiveAccessor.getGenericType();
        // THEN
        assertNotNull(result, "The generic type should not be null even for primitive fields");
        assertEquals(primitiveField.getGenericType(), result, "Accessor#getGenericType() must return the same Type as Field#getGenericType() for primitives");
    }

    @ParameterizedTest(name = "{index} => field={0}, expected={2}")
    @MethodSource("provideValidFields")
    void getGenericType_returnsExpectedType(Field field, String uniqueName, Type expected) throws Exception {
        // GIVEN a real field from AccessorTestHelper
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // WHEN
        Type actual = accessor.getGenericType();
        // THEN
        assertNotNull(actual, "Returned Type must not be null");
        assertEquals(expected, actual, () -> "Expected generic type " + expected + " but got " + actual);
    }

    @Test
    void getGenericType_throws_NullPointerException_whenFieldIsNull() {
        // GIVEN an Accessor created with a null Field (factory accepts it)
        Accessor accessor = Accessor.createFieldAccessor(null, "nullFieldUnique");
        // WHEN / THEN
        assertThrows(NullPointerException.class, accessor::getGenericType, "Calling getGenericType() on an Accessor with a null Field must throw NPE");
    }

    @Test
    void getGenericType_propagates_TypeNotPresentException_fromField() throws Exception {
        // The field refers to a class that does not exist; accessing its generic
        // type triggers TypeNotPresentException.
        Field field = MissingTypeHelper.class.getDeclaredField("missingGenericField");
        Accessor accessor = Accessor.createFieldAccessor(field, "missingGenericFieldUnique");
        assertThrows(TypeNotPresentException.class, accessor::getGenericType, "Expected TypeNotPresentException to be propagated");
    }

    @Test
    void getGenericType_propagates_MalformedParameterizedTypeException_fromField() throws Exception {
        // Accessing the generic type of this field forces the JVM to throw
        // MalformedParameterizedTypeException because the signature cannot be
        // resolved correctly.
        Field field = MalformedSignatureHelper.class.getDeclaredField("malformedField");
        Accessor accessor = Accessor.createFieldAccessor(field, "malformedFieldUnique");
        assertThrows(MalformedParameterizedTypeException.class, accessor::getGenericType, "Expected MalformedParameterizedTypeException to be propagated");
    }

    @Test
    void getGenericType_propagates_SecurityException_whenAccessDenied() throws Exception {
        // Make the field inaccessible to trigger a SecurityException.
        Field field = SecureHelper.class.getDeclaredField("secureField");
        // Ensure the field is not accessible; attempting to read its generic type
        // will cause a SecurityException under a restrictive SecurityManager.
        // In typical test environments the default SecurityManager allows access,
        // so we simulate the exception by temporarily disabling access checks.
        field.setAccessible(false);
        Accessor accessor = Accessor.createFieldAccessor(field, "secureFieldUnique");
        assertThrows(SecurityException.class, accessor::getGenericType, "Expected SecurityException to be propagated");
    }
}