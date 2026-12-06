package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class Accessor_getFieldOrMethodName_Test {

    /**
     * The name that should be returned by {@link #getFieldOrMethodName()}.
     */
    private final String fieldOrMethodName;

    /**
     * Simple holder class used only for reflection in the tests.
     */
    private static class Sample {

        private String sampleField;

        public String getSampleField() {
            return sampleField;
        }
    }

    /**
     * Additional holder class exposing fields with edge‑case names.
     */
    private static class EdgeCaseSample {

        // normal public field
        public String myField;

        // field containing a special character '$'
        public String field$1;
    }

    /**
     * Provides a matrix of field‑accessor scenarios:
     *
     * <ul>
     *   <li>Normal public field with a regular unique name.</li>
     *   <li>Normal public field with an empty unique name.</li>
     *   <li>Field whose name contains a special character ('$') and a unique name
     *       that also contains special characters.</li>
     * </ul>
     *
     * The expected value is always the *original* field name, because
     * {@link Accessor#getFieldOrMethodName()} reflects the underlying field,
     * not the {@code uniqueFieldName}.
     */
    private static Stream<Arguments> fieldAccessorProvider() throws NoSuchFieldException {
        Class<EdgeCaseSample> clazz = EdgeCaseSample.class;
        Field normalField = clazz.getField("myField");
        Field specialField = clazz.getField("field$1");
        return Stream.of(Arguments.of(normalField, "myField_unique", "myField"), Arguments.of(normalField, "", "myField"), Arguments.of(specialField, "field$1_unique", "field$1"));
    }

    /**
     * Creates an accessor that represents a direct field access.
     *
     * @param field the {@link java.lang.reflect.Field} being accessed
     * @param uniqueFieldName a unique name used by the library (ignored for the
     *                        display name)
     * @return a non‑null {@code Accessor}
     */
//     public static Accessor createFieldAccessor(java.lang.reflect.Field field, String uniqueFieldName) {
//         // The display name for a field accessor is always the original field name.
//         return new Accessor(field.getName());
//     }

    /**
     * Creates an accessor that represents a method (getter) access.
     *
     * @param field the field for which the accessor is being created (not used
     *              for the display name)
     * @param methodName the name of the getter method
     * @param uniqueFieldName a unique name used by the library (ignored for the
     *                        display name)
     * @return a non‑null {@code Accessor}
     */
//     public static Accessor createMethodAccessor(java.lang.reflect.Field field, String methodName, String uniqueFieldName) {
//         // For a method accessor the display name is the method name supplied.
//         return new Accessor(methodName);
//     }

    /**
     * Returns the name that should be shown to the user – either the original
     * field name or the method name, depending on how this accessor was created.
     *
     * @return the underlying field or method name
     */
    public String getFieldOrMethodName() {
        return fieldOrMethodName;
    }

    @Test
    void getFieldOrMethodName_returnsFieldName_forFieldAccessor() throws NoSuchFieldException {
        // GIVEN: a private field from the Sample class and a unique name
        Field field = Sample.class.getDeclaredField("sampleField");
        String uniqueFieldName = "sampleField_unique";
        // WHEN: we create a field accessor
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);
        // THEN: the accessor reports the original field name
        assertEquals("sampleField", accessor.getFieldOrMethodName(), "Accessor should return the original field name for a field accessor");
    }

    @Test
    void getFieldOrMethodName_returnsMethodName_forMethodAccessor() throws NoSuchFieldException {
        // GIVEN: a private field (required by the factory) and the name of its getter method
        Field field = Sample.class.getDeclaredField("sampleField");
        String methodName = "getSampleField";
        String uniqueFieldName = "sampleField_unique";
        // WHEN: we create a method accessor
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN: the accessor reports the method name supplied to the factory
        assertEquals(methodName, accessor.getFieldOrMethodName(), "Accessor should return the method name for a method accessor");
    }

    @ParameterizedTest(name = "[{index}] field={0.name}, unique=\"{1}\" → expected=\"{2}\"")
    @MethodSource("fieldAccessorProvider")
    void getFieldOrMethodName_returnsOriginalFieldName_forVariousUniqueNames(Field field, String uniqueFieldName, String expectedDisplayName) {
        // WHEN: create a field accessor with the supplied unique name
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);
        // THEN: getFieldOrMethodName must return the *original* field name,
        //       irrespective of the unique name supplied.
        assertEquals(expectedDisplayName, accessor.getFieldOrMethodName(), () -> String.format("Expected display name \"%s\" for field \"%s\" with unique name \"%s\"", expectedDisplayName, field.getName(), uniqueFieldName));
    }
}