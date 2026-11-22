package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Accessor_getUniqueFieldName_Test {

    /**
     * Simple POJO used for reflective access in the original tests.
     */
    private static class Sample {

        public String publicField = "value";

        private int privateField = 42;

        public String getPublicField() {
            return publicField;
        }

        private int getPrivateField() {
            return privateField;
        }
    }

    /**
     * Additional class used for the JSON‑driven test cases.
     */
    private static class SampleClass {

        private String value = "sample";

        public static String staticValue = "static";

        public String getValue() {
            return value;
        }

        public static String getStaticValue() {
            return staticValue;
        }
    }

    private static Stream<Arguments> fieldAccessorProvider() throws NoSuchFieldException {
        Field valueField = SampleClass.class.getDeclaredField("value");
        return Stream.of(Arguments.of("Non‑empty unique field name", valueField, "unique_1", "unique_1"), Arguments.of("Empty unique field name", valueField, "", ""), Arguments.of("Null unique field name", valueField, null, null));
    }

    private static Stream<Arguments> methodAccessorProvider() throws NoSuchFieldException {
        Field valueField = SampleClass.class.getDeclaredField("value");
        Field staticValueField = SampleClass.class.getDeclaredField("staticValue");
        return Stream.of(Arguments.of("Non‑empty unique method name", valueField, "getValue", "uniqueMethod_1", "uniqueMethod_1"), Arguments.of("Empty unique method name", valueField, "getValue", "", ""), Arguments.of("Null unique method name", valueField, "getValue", null, null), Arguments.of("Static field accessor unique name", staticValueField, "getStaticValue", "unique_static", "unique_static"), Arguments.of("Special‑character unique name", valueField, "getValue", "uni@#$_name", "uni@#$_name"));
    }

    /**
     * Verify that a field accessor returns the exact unique field name supplied at creation.
     */
    @Test
    void testGetUniqueFieldName_FieldAccessor() throws Exception {
        // Arrange: obtain a public field via reflection
        Field field = Sample.class.getField("publicField");
        String expectedUniqueName = "uniquePublicField";
        // Act: create the accessor using the static factory
        Accessor accessor = Accessor.createFieldAccessor(field, expectedUniqueName);
        // Assert: the accessor should return the unique name unchanged
        assertNotNull(accessor, "Accessor should not be null");
        assertEquals(expectedUniqueName, accessor.getUniqueFieldName(), "getUniqueFieldName should return the unique name supplied to the factory");
    }

    /**
     * Verify that a method accessor (accessing a field via a getter) also returns the supplied
     * unique field name.
     */
    @Test
    void testGetUniqueFieldName_MethodAccessor() throws Exception {
        // Arrange: obtain the private field and the corresponding getter method name
        Field field = Sample.class.getDeclaredField("privateField");
        String methodName = "getPrivateField";
        String expectedUniqueName = "uniquePrivateField";
        // Act: create a method accessor via the factory method
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, expectedUniqueName);
        // Assert: the accessor should expose the unique name unchanged
        assertNotNull(accessor, "Accessor should not be null");
        assertEquals(expectedUniqueName, accessor.getUniqueFieldName(), "getUniqueFieldName should return the unique name supplied to the method accessor factory");
    }

    /**
     * Ensure that calling {@code getUniqueFieldName()} repeatedly returns a consistent value.
     */
    @Test
    void testGetUniqueFieldName_Idempotent() throws Exception {
        // Arrange
        Field field = Sample.class.getField("publicField");
        String uniqueName = "consistentName";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // Act & Assert
        for (int i = 0; i < 5; i++) {
            assertEquals(uniqueName, accessor.getUniqueFieldName(), "Repeated calls to getUniqueFieldName must return the same value");
        }
    }

    /**
     * Parameterized test for field accessor scenarios.
     *
     * Covers:
     *   - non‑empty unique name
     *   - empty unique name
     *   - {@code null} unique name
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fieldAccessorProvider")
    void testGetUniqueFieldName_FieldAccessor_Parameterized(String description, Field field, String uniqueFieldName, String expected) throws Exception {
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);
        assertNotNull(accessor, "Accessor should not be null");
        // The getter should return exactly what was supplied (including null or empty).
        assertEquals(expected, accessor.getUniqueFieldName(), "Unique field name mismatch for case: " + description);
    }

    /**
     * Parameterized test for method accessor scenarios.
     *
     * Covers:
     *   - normal unique name
     *   - empty unique name
     *   - {@code null} unique name
     *   - static field accessor
     *   - special‑character unique name
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("methodAccessorProvider")
    void testGetUniqueFieldName_MethodAccessor_Parameterized(String description, Field field, String methodName, String uniqueFieldName, String expected) throws Exception {
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        assertNotNull(accessor, "Accessor should not be null");
        assertEquals(expected, accessor.getUniqueFieldName(), "Unique method name mismatch for case: " + description);
    }
}
