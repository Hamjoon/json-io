package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class Accessor_getActualFieldName_Test {

    /**
     * Simple class used only to obtain a {@link Field} instance for testing.
     */
    private static class Dummy {

        public String testField;
    }

    /**
     * Public instance field
     */
    private static class DummyPublic {

        public String publicField;
    }

    /**
     * Private instance field
     */
    private static class DummyPrivate {

        private String privateField;
    }

    /**
     * Protected instance field
     */
    private static class DummyProtected {

        protected String protectedField;
    }

    /**
     * Package‑private (default) instance field
     */
    private static class DummyPackage {

        String packageField;
    }

    /**
     * Static field
     */
    private static class DummyStatic {

        public static String STATIC_FIELD;
    }

    /**
     * Final field
     */
    private static class DummyFinal {

        public final String finalField = "value";
    }

    /**
     * Volatile field
     */
    private static class DummyVolatile {

        public volatile String volatileField;
    }

    /**
     * Superclass used for inheritance tests
     */
    private static class SuperClass {

        public String superField;
    }

    /**
     * Subclass that inherits and also shadows a field
     */
    private static class SubClass extends SuperClass {

        // own field
        public String subField;

        // shadows SuperClass.superField
        public String superField;
    }

    /**
     * Fields with special characters
     */
    private static class DummySpecial {

        public String $dollarField;

        public String field_with_underscore;

        public String field$With$Dollar;
    }

    /**
     * Class used for method‑accessor tests
     */
    private static class DummyMethod {

        private String methodField;

        public String getMethodField() {
            return methodField;
        }
    }

    private static Stream<Arguments> standardFieldProvider() {
        return Stream.of(Arguments.of("publicField", "publicField"), Arguments.of("privateField", "privateField"), Arguments.of("STATIC_FIELD", "STATIC_FIELD"));
    }

    private static Stream<Arguments> protectedAndPackageProvider() {
        return Stream.of(Arguments.of("protectedField", "protectedField"), Arguments.of("packageField", "packageField"));
    }

    private static Stream<Arguments> finalAndVolatileProvider() {
        return Stream.of(Arguments.of("finalField", "finalField"), Arguments.of("volatileField", "volatileField"));
    }

    private static Stream<Arguments> inheritedFieldProvider() {
        return Stream.of(Arguments.of("superField", "superField"));
    }

    private static Stream<Arguments> shadowedFieldProvider() {
        return Stream.of(// subclass's own field
        Arguments.of("superField", "superField"));
    }

    private static Stream<Arguments> specialCharProvider() {
        return Stream.of(Arguments.of("$dollarField", "$dollarField"), Arguments.of("field_with_underscore", "field_with_underscore"), Arguments.of("field$With$Dollar", "field$With$Dollar"));
    }

    @Test
    void getActualFieldName_returnsFieldNameFromFieldAccessor() throws NoSuchFieldException {
        // GIVEN: a public field on a dummy class and an Accessor created via the public factory.
        Field field = Dummy.class.getField("testField");
        String uniqueName = "uniqueTestFieldName";
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // WHEN: we retrieve the actual field name from the accessor.
        String actualName = accessor.getActualFieldName();
        // THEN: the name matches the underlying field's name.
        assertEquals(field.getName(), actualName, "Accessor#getActualFieldName() should return the exact name of the wrapped field");
    }

    @ParameterizedTest(name = "[{index}] Standard field ''{0}'' should return its name")
    @MethodSource("standardFieldProvider")
    void getActualFieldName_standardFields(String fieldName, String expected) throws NoSuchFieldException {
        // GIVEN a field with the requested visibility/modifier
        Class<?> holder = switch(fieldName) {
            case "publicField" ->
                DummyPublic.class;
            case "privateField" ->
                DummyPrivate.class;
            case "STATIC_FIELD" ->
                DummyStatic.class;
            default ->
                throw new IllegalArgumentException("Unexpected field: " + fieldName);
        };
        Field field = holder.getDeclaredField(fieldName);
        // allow access to private fields
        field.setAccessible(true);
        // AND an Accessor built via the public factory
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        // WHEN retrieving the actual field name
        String actual = accessor.getActualFieldName();
        // THEN the name matches the underlying field's name
        assertEquals(expected, actual, "Accessor#getActualFieldName() must return the exact field name irrespective of visibility or static modifier");
    }

    @ParameterizedTest(name = "[{index}] Protected/package field ''{0}'' should return its name")
    @MethodSource("protectedAndPackageProvider")
    void getActualFieldName_protectedAndPackageFields(String fieldName, String expected) throws NoSuchFieldException {
        Class<?> holder = switch(fieldName) {
            case "protectedField" ->
                DummyProtected.class;
            case "packageField" ->
                DummyPackage.class;
            default ->
                throw new IllegalArgumentException("Unexpected field: " + fieldName);
        };
        Field field = holder.getDeclaredField(fieldName);
        field.setAccessible(true);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        assertEquals(expected, accessor.getActualFieldName(), "Visibility (protected / package‑private) must not affect getActualFieldName()");
    }

    @ParameterizedTest(name = "[{index}] Final/volatile field ''{0}'' should return its name")
    @MethodSource("finalAndVolatileProvider")
    void getActualFieldName_finalAndVolatileFields(String fieldName, String expected) throws NoSuchFieldException {
        Class<?> holder = switch(fieldName) {
            case "finalField" ->
                DummyFinal.class;
            case "volatileField" ->
                DummyVolatile.class;
            default ->
                throw new IllegalArgumentException("Unexpected field: " + fieldName);
        };
        Field field = holder.getDeclaredField(fieldName);
        field.setAccessible(true);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        assertEquals(expected, accessor.getActualFieldName(), "Modifiers like final or volatile must not change the returned field name");
    }

    @ParameterizedTest(name = "[{index}] Inherited field ''{0}'' should return its original name")
    @MethodSource("inheritedFieldProvider")
    void getActualFieldName_inheritedField(String fieldName, String expected) throws NoSuchFieldException {
        // Field is declared in SuperClass but accessed via SubClass
        // public inheritance works via getField
        Field field = SubClass.class.getField(fieldName);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        assertEquals(expected, accessor.getActualFieldName(), "Accessor must report the name of the field as declared in the superclass");
    }

    @ParameterizedTest(name = "[{index}] Shadowed field ''{0}'' should return subclass's name")
    @MethodSource("shadowedFieldProvider")
    void getActualFieldName_shadowedField(String fieldName, String expected) throws NoSuchFieldException {
        // The subclass declares its own field with the same name, hiding the superclass field.
        // gets the subclass's field
        Field field = SubClass.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        assertEquals(expected, accessor.getActualFieldName(), "When a field is shadowed, the Accessor must reflect the declaring class's field name");
    }

    @ParameterizedTest(name = "[{index}] Special‑character field ''{0}'' should be returned unchanged")
    @MethodSource("specialCharProvider")
    void getActualFieldName_specialCharacterFields(String fieldName, String expected) throws NoSuchFieldException {
        Field field = DummySpecial.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-" + fieldName);
        assertEquals(expected, accessor.getActualFieldName(), "Field names containing dollars or underscores must be returned exactly");
    }

    @Test
    @DisplayName("Method accessor should still return the underlying field's actual name")
    void getActualFieldName_methodAccessor() throws NoSuchFieldException {
        // GIVEN a private field that is accessed via a getter method
        Field field = DummyMethod.class.getDeclaredField("methodField");
        field.setAccessible(true);
        String methodName = "getMethodField";
        // WHEN we build a method‑based Accessor
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, "unique-methodField");
        // THEN the reported name is the real field name, not the method name
        assertEquals("methodField", accessor.getActualFieldName(), "Method‑based Accessor must expose the underlying field name");
    }

    @Test
    @DisplayName("Null internal field should cause NullPointerException")
    void getActualFieldName_nullInternalField() throws Exception {
        // Create a normal accessor first
        Field field = DummyPublic.class.getDeclaredField("publicField");
        field.setAccessible(true);
        Accessor accessor = Accessor.createFieldAccessor(field, "unique-null");
        // Use reflection to replace the private final 'field' with null
        java.lang.reflect.Field internal = Accessor.class.getDeclaredField("field");
        internal.setAccessible(true);
        internal.set(accessor, null);
        // Expect NPE when invoking getActualFieldName()
        assertThrows(NullPointerException.class, accessor::getActualFieldName, "When the internal Field reference is null, getActualFieldName() must throw NPE");
    }
}
