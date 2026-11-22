package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Accessor_isMethod_Test {

    private Accessor fieldAccessor;

    private Accessor methodAccessor;

    /**
     * Simple bean used for reflection in the tests.
     */
    private static class SampleBean {

        private int value = 42;

        public int getValue() {
            return value;
        }
    }

    /**
     * Additional sample class that contains the members required for the extended test matrix.
     */
    private static class Sample {

        // fields
        private int value;

        private static final int CONST = 99;

        private String hidden;

        // methods
        public int getValue() {
            return value;
        }

        private String secret() {
            return "secret";
        }

        public static String staticMethod() {
            return "static";
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the field that will be used for the two simple baseline tests.
        Field valueField = SampleBean.class.getDeclaredField("value");
        // Create an accessor that works directly with the field.
        fieldAccessor = Accessor.createFieldAccessor(valueField, "uniqueField");
        // Create an accessor that works via the getter method.
        methodAccessor = Accessor.createMethodAccessor(valueField, "getValue", "uniqueMethod");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps the GC and makes the test state explicit.
        fieldAccessor = null;
        methodAccessor = null;
    }

    private static Stream<Arguments> fieldAccessorProvider() throws NoSuchFieldException {
        return Stream.of(Arguments.of("Field accessor for ordinary private field should be false", Sample.class.getDeclaredField("value"), "sample_value"), Arguments.of("Field accessor for static final field should be false", Sample.class.getDeclaredField("CONST"), "sample_CONST"), Arguments.of("Field accessor for private field should be false", Sample.class.getDeclaredField("hidden"), "sample_hidden"));
    }

    private static Stream<Arguments> methodAccessorProvider() throws NoSuchFieldException {
        return Stream.of(Arguments.of("Method accessor for public instance getter should be true", Sample.class.getDeclaredField("value"), "getValue", "sample_getValue"), Arguments.of("Method accessor for private method should be true", Sample.class.getDeclaredField("value"), "secret", "sample_secret"), Arguments.of("Method accessor for static method should be true", Sample.class.getDeclaredField("value"), "staticMethod", "sample_staticMethod"));
    }

    @Test
    void isMethod_returnsFalse_forFieldAccessor() {
        // GIVEN – fieldAccessor created in @BeforeEach
        // WHEN
        boolean result = fieldAccessor.isMethod();
        // THEN
        assertFalse(result, "Field accessor should report isMethod == false");
    }

    @Test
    void isMethod_returnsTrue_forMethodAccessor() {
        // GIVEN – methodAccessor created in @BeforeEach
        // WHEN
        boolean result = methodAccessor.isMethod();
        // THEN
        assertTrue(result, "Method accessor should report isMethod == true");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("fieldAccessorProvider")
    void fieldAccessor_isMethod_alwaysFalse(String description, Field field, String uniqueName) throws Exception {
        // GIVEN a field accessor built from the supplied field
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // WHEN
        boolean result = accessor.isMethod();
        // THEN
        assertFalse(result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("methodAccessorProvider")
    void methodAccessor_isMethod_alwaysTrue(String description, Field field, String methodName, String uniqueName) throws Exception {
        // GIVEN a method accessor built from the supplied field and method name
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueName);
        // WHEN
        boolean result = accessor.isMethod();
        // THEN
        assertTrue(result, description);
    }

    @Test
    void createFieldAccessor_nullField_throwsIllegalArgumentException() {
        // GIVEN a null Field argument
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> Accessor.createFieldAccessor(null, "sample_null"), "Creating a field accessor with a null Field must throw IllegalArgumentException");
    }

    @Test
    void createFieldAccessor_nullUniqueName_throwsIllegalArgumentException() throws NoSuchFieldException {
        // GIVEN a valid Field but a null unique name
        Field field = Sample.class.getDeclaredField("value");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> Accessor.createFieldAccessor(field, null), "Creating a field accessor with a null uniqueFieldName must throw IllegalArgumentException");
    }

    @Test
    void createMethodAccessor_nullField_throwsIllegalArgumentException() {
        // GIVEN a null Field argument
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(null, "getValue", "sample_getValue"), "Creating a method accessor with a null Field must throw IllegalArgumentException");
    }

    @Test
    void createMethodAccessor_nullMethodName_throwsIllegalArgumentException() throws NoSuchFieldException {
        // GIVEN a valid Field but a null method name
        Field field = Sample.class.getDeclaredField("value");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(field, null, "sample_nullMethod"), "Creating a method accessor with a null methodName must throw IllegalArgumentException");
    }

    @Test
    void createMethodAccessor_emptyMethodName_throwsIllegalArgumentException() throws NoSuchFieldException {
        // GIVEN a valid Field but an empty method name
        Field field = Sample.class.getDeclaredField("value");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(field, "", "sample_emptyMethod"), "Creating a method accessor with an empty methodName must throw IllegalArgumentException");
    }

    @Test
    void createMethodAccessor_nonExistentMethod_throwsNoSuchMethodException() throws NoSuchFieldException {
        // GIVEN a valid Field and a method name that does not exist in Sample
        Field field = Sample.class.getDeclaredField("value");
        // WHEN / THEN
        assertThrows(NoSuchMethodException.class, () -> Accessor.createMethodAccessor(field, "doesNotExist", "sample_missingMethod"), "Creating a method accessor for a non‑existent method must throw NoSuchMethodException");
    }

    @Test
    void createMethodAccessor_nullUniqueName_throwsIllegalArgumentException() throws NoSuchFieldException {
        // GIVEN a valid Field and method name but a null unique field name
        Field field = Sample.class.getDeclaredField("value");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(field, "getValue", null), "Creating a method accessor with a null uniqueFieldName must throw IllegalArgumentException");
    }
}
