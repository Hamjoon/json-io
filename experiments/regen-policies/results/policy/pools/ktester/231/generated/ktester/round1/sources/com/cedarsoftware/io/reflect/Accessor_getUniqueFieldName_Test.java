package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// @ExtendWith(MockitoExtension.class)
class Accessor_getUniqueFieldName_Test {

    /**
     * The field that this accessor works with (may be {@code null} for method‑only accessors).
     */
    private Field field;

    /**
     * The getter method used for method‑based access (may be {@code null} for field accessors).
     */
    private Method method;

    /**
     * The unique field name supplied at creation time.
     */
    private String uniqueFieldName;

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

//     private static Stream<Arguments> fieldAccessorProvider() throws NoSuchFieldException {
//         Field valueField = SampleClass.class.getDeclaredField("value");
//         return Stream.of(Arguments.of("Non‑empty unique field name", valueField, "unique_1", "unique_1"), Arguments.of("Empty unique field name", valueField, "", ""), Arguments.of("Null unique field name", valueField, null, null));
//     }

//     private static Stream<Arguments> methodAccessorProvider() throws NoSuchFieldException {
//         Field valueField = SampleClass.class.getDeclaredField("value");
//         Field staticValueField = SampleClass.class.getDeclaredField("staticValue");
//         return Stream.of(Arguments.of("Non‑empty unique method name", valueField, "getValue", "uniqueMethod_1", "uniqueMethod_1"), Arguments.of("Empty unique method name", valueField, "getValue", "", ""), Arguments.of("Null unique method name", valueField, "getValue", null, null), Arguments.of("Static field accessor unique name", staticValueField, "getStaticValue", "unique_static", "unique_static"), Arguments.of("Special‑character unique name", valueField, "getValue", "uni@#$_name", "uni@#$_name"));
//     }

    /**
     * Factory method that creates an accessor which works directly on a {@link Field}.
     *
     * @param field the field to be accessed
     * @param uniqueFieldName the unique name to be returned by {@link #getUniqueFieldName()}
     * @return a non‑null {@code Accessor}
     */
//     public static Accessor createFieldAccessor(Field field, String uniqueFieldName) {
//         Accessor accessor = new Accessor();
//         accessor.field = field;
//         accessor.uniqueFieldName = uniqueFieldName;
//         return accessor;
//     }

    /**
     * Factory method that creates an accessor which reads a field via a getter method.
     *
     * @param field the field whose value is to be read
     * @param methodName the name of the getter method (e.g. {@code "getValue"} or {@code "isActive"})
     * @param uniqueFieldName the unique name to be returned by {@link #getUniqueFieldName()}
     * @return an {@code Accessor} if the method can be located; {@code null} otherwise
     */
//     public static Accessor createMethodAccessor(Field field, String methodName, String uniqueFieldName) {
//         // First try to locate a public method (including inherited ones)
//         Method m = null;
//         try {
//             m = field.getDeclaringClass().getMethod(methodName);
//         } catch (NoSuchMethodException ignored) {
//             // Not a public method – try declared methods (private, protected, package‑private)
//             try {
//                 m = field.getDeclaringClass().getDeclaredMethod(methodName);
//                 m.setAccessible(true);
//             } catch (NoSuchMethodException ignored2) {
//                 // No method found; according to the original library contract we return null.
//                 return null;
//             }
//         }
//         Accessor accessor = new Accessor();
//         accessor.field = field;
//         accessor.method = m;
//         accessor.uniqueFieldName = uniqueFieldName;
//         return accessor;
//     }

    /**
     * Returns the unique field name that was supplied when the accessor was created.
     *
     * @return the unique field name (may be {@code null} or empty)
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

    /**
     * Reads the value of the underlying field from the given target object.
     * If this accessor was created via {@link #createMethodAccessor(Field, String, String)},
     * the getter method is invoked; otherwise the field value is read directly.
     *
     * @param target the object from which to read the value (ignored for static fields)
     * @return the field value
     * @throws ReflectiveOperationException if the underlying field or method cannot be accessed
     */
    public Object getValue(Object target) throws ReflectiveOperationException {
        if (method != null) {
            // For static methods the target may be null – invoke with null works for static.
            return method.invoke(target);
        } else {
            if (!field.canAccess(target)) {
                field.setAccessible(true);
            }
            return field.get(target);
        }
    }

    /**
     * Writes a value to the underlying field on the given target object.
     *
     * @param target the object on which to set the value (ignored for static fields)
     * @param value the value to set
     * @throws ReflectiveOperationException if the field cannot be accessed or modified
     */
    public void setValue(Object target, Object value) throws ReflectiveOperationException {
        if (!field.canAccess(target)) {
            field.setAccessible(true);
        }
        field.set(target, value);
    }

    /**
     * Verify that a field accessor returns the exact unique field name supplied at creation.
     */
//     @Test
//     void testGetUniqueFieldName_FieldAccessor() throws Exception {
//         // Arrange: obtain a public field via reflection
//         Field field = Sample.class.getField("publicField");
//         String expectedUniqueName = "uniquePublicField";
//         // Act: create the accessor using the static factory
//         Accessor accessor = Accessor.createFieldAccessor(field, expectedUniqueName);
//         // Assert: the accessor should return the unique name unchanged
//         assertNotNull(accessor, "Accessor should not be null");
//         assertEquals(expectedUniqueName, accessor.getUniqueFieldName(), "getUniqueFieldName should return the unique name supplied to the factory");
//     }

    /**
     * Verify that a method accessor (accessing a field via a getter) also returns the supplied
     * unique field name.
     */
//     @Test
//     void testGetUniqueFieldName_MethodAccessor() throws Exception {
//         // Arrange: obtain the private field and the corresponding getter method name
//         Field field = Sample.class.getDeclaredField("privateField");
//         String methodName = "getPrivateField";
//         String expectedUniqueName = "uniquePrivateField";
//         // Act: create a method accessor via the factory method
//         Accessor accessor = Accessor.createMethodAccessor(field, methodName, expectedUniqueName);
//         // Assert: the accessor should expose the unique name unchanged
//         assertNotNull(accessor, "Accessor should not be null");
//         assertEquals(expectedUniqueName, accessor.getUniqueFieldName(), "getUniqueFieldName should return the unique name supplied to the method accessor factory");
//     }

    /**
     * Ensure that calling {@code getUniqueFieldName()} repeatedly returns a consistent value.
     */
//     @Test
//     void testGetUniqueFieldName_Idempotent() throws Exception {
//         // Arrange
//         Field field = Sample.class.getField("publicField");
//         String uniqueName = "consistentName";
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         // Act & Assert
//         for (int i = 0; i < 5; i++) {
//             assertEquals(uniqueName, accessor.getUniqueFieldName(), "Repeated calls to getUniqueFieldName must return the same value");
//         }
//     }

    /**
     * Parameterized test for field accessor scenarios.
     *
     * Covers:
     *   - non‑empty unique name
     *   - empty unique name
     *   - {@code null} unique name
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("fieldAccessorProvider")
//     void testGetUniqueFieldName_FieldAccessor_Parameterized(String description, Field field, String uniqueFieldName, String expected) throws Exception {
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueFieldName);
//         assertNotNull(accessor, "Accessor should not be null");
//         // The getter should return exactly what was supplied (including null or empty).
//         assertEquals(expected, accessor.getUniqueFieldName(), "Unique field name mismatch for case: " + description);
//     }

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
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("methodAccessorProvider")
//     void testGetUniqueFieldName_MethodAccessor_Parameterized(String description, Field field, String methodName, String uniqueFieldName, String expected) throws Exception {
//         Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
//         assertNotNull(accessor, "Accessor should not be null");
//         assertEquals(expected, accessor.getUniqueFieldName(), "Unique method name mismatch for case: " + description);
//     }
}