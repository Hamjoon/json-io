package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Accessor_getUniqueFieldName_Test {

    private Field publicIntField;

    private Field privateStringField;

    private Accessor fieldAccessor;

    private Accessor methodAccessor;

    /**
     * Simple class used only for reflective field access in the tests.
     */
    private static class Sample {

        public int publicInt;

        private String privateString;

        public String getPrivateString() {
            return privateString;
        }
    }

    /**
     * Class used for the exhaustive JSON‑driven test cases.
     */
    private static class SampleClass {

        private int value;

        public int getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        // Obtain reflective Field objects from the Sample class.
        publicIntField = Sample.class.getDeclaredField("publicInt");
        privateStringField = Sample.class.getDeclaredField("privateString");
        // Create an Accessor that works directly on a field.
        fieldAccessor = Accessor.createFieldAccessor(publicIntField, "uniquePublicInt");
        // Create an Accessor that works via a getter method.
        // The API requires the underlying field, the unique name, and the
        // getter method name as a String.
        methodAccessor = Accessor.createMethodAccessor(privateStringField, "uniquePrivateString", "getPrivateString");
    }

    /**
     * Provides arguments for field‑accessor tests.
     *
     * Each argument consists of:
     *   - the unique field name to pass to {@code createFieldAccessor}
     *   - the expected result from {@code getUniqueFieldName()}
     */
    private static Stream<Arguments> fieldAccessorProvider() throws NoSuchFieldException {
        Field valueField = SampleClass.class.getDeclaredField("value");
        // Very long string (10 000 'a's)
        String longString = new String(new char[10_000]).replace('\0', 'a');
        return Stream.of(// Normal non‑empty identifier
        arguments(valueField, "unique_123", "unique_123", "Verify that getUniqueFieldName() returns the exact string supplied to createFieldAccessor() for a normal, non‑empty identifier."), // Empty string
        arguments(valueField, "", "", "Check that an empty string passed as uniqueFieldName is stored and returned unchanged."), // Unicode / special characters
        arguments(valueField, "spécial_ß∂ƒ", "spécial_ß∂ƒ", "Ensure that Unicode and special characters are preserved in the unique field name."), // Null value (implementation permits null)
        arguments(valueField, null, null, "Validate behavior when null is supplied as uniqueFieldName (if the implementation permits null). The method should return null."), // Whitespace only
        arguments(valueField, "   ", "   ", "A unique field name consisting solely of whitespace characters must be stored and returned exactly."), // Very long identifier
        arguments(valueField, longString, longString, "A very long (10 000 characters) unique field name should be handled without truncation or error."), // Control characters
        arguments(valueField, "\n\tunique\rName", "\n\tunique\rName", "Control characters (newline, tab, carriage‑return) inside the unique name must be preserved."));
    }

    /**
     * Provides arguments for method‑accessor tests.
     *
     * Each argument consists of:
     *   - the unique field name to pass to {@code createMethodAccessor}
     *   - the expected result from {@code getUniqueFieldName()}
     */
    private static Stream<Arguments> methodAccessorProvider() throws NoSuchFieldException {
        Field valueField = SampleClass.class.getDeclaredField("value");
        // Very long string (10 000 'a's)
        String longString = new String(new char[10_000]).replace('\0', 'a');
        return Stream.of(// Normal non‑empty identifier
        arguments(valueField, "getValue", "methodUnique_456", "methodUnique_456", "When a method accessor is created via createMethodAccessor, getUniqueFieldName() should return the exact non‑empty identifier supplied."), // Empty string
        arguments(valueField, "getValue", "", "", "An empty string supplied as uniqueFieldName to a method accessor must be stored and returned unchanged."), // Unicode / special characters
        arguments(valueField, "getValue", "spécial_ß∂ƒMethod", "spécial_ß∂ƒMethod", "Unicode and special characters in the unique name must be preserved for a method accessor."), // Null value (implementation permits null)
        arguments(valueField, "getValue", null, null, "If null is passed as uniqueFieldName to createMethodAccessor, getUniqueFieldName() should return null (implementation permits null)."));
    }

    @Test
    void getUniqueFieldName_returnsSuppliedName_forFieldAccessor() {
        assertEquals("uniquePublicInt", fieldAccessor.getUniqueFieldName(), "The unique field name supplied to createFieldAccessor should be returned unchanged.");
    }

    @Test
    void getUniqueFieldName_returnsSuppliedName_forMethodAccessor() {
        assertEquals("uniquePrivateString", methodAccessor.getUniqueFieldName(), "The unique field name supplied to createMethodAccessor should be returned unchanged.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("fieldAccessorProvider")
    void getUniqueFieldName_fieldAccessor_cases(Field field, String suppliedUniqueName, String expected, String description) {
        Accessor accessor = Accessor.createFieldAccessor(field, suppliedUniqueName);
        assertEquals(expected, accessor.getUniqueFieldName(), "Failed case: " + description);
    }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("methodAccessorProvider")
//     void getUniqueFieldName_methodAccessor_cases(Field field, String methodName, String suppliedUniqueName, String expected, String description) {
//         Accessor accessor = Accessor.createMethodAccessor(field, suppliedUniqueName, getterMethodName);
//         assertEquals(expected, accessor.getUniqueFieldName(), "Failed case: " + description);
//     }

    @Test
    void getUniqueFieldName_multipleCalls_returnConsistentValue() throws NoSuchFieldException {
        // Setup a field accessor with a regular identifier.
        Field valueField = SampleClass.class.getDeclaredField("value");
        Accessor accessor = Accessor.createFieldAccessor(valueField, "repeat");
        // Call the method multiple times and assert the result never changes.
        String first = accessor.getUniqueFieldName();
        String second = accessor.getUniqueFieldName();
        String third = accessor.getUniqueFieldName();
        assertAll(() -> assertEquals("repeat", first, "First call should return the supplied name."), () -> assertEquals(first, second, "Second call should return the same value as the first."), () -> assertEquals(second, third, "Third call should return the same value as the second."));
    }
}