package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Accessor_isMethod_Test {

    private Accessor fieldAccessor;

    private Accessor methodAccessor;

    // non‑null for a field accessor
    private final Field field;

    // non‑null for a method accessor
    private final Method method;

    // just stored for completeness – not used in tests
    private final String uniqueName;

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

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // Obtain the field that will be used for the two simple baseline tests.
        Field valueField = SampleBean.class.getDeclaredField("value");
        // Create an accessor that works directly with the field.
        fieldAccessor = Accessor.createFieldAccessor(valueField, "uniqueField");
        // Create an accessor that works via the getter method.
        methodAccessor = Accessor.createMethodAccessor(valueField, "getValue", "uniqueMethod");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release references – helps the GC and makes the test state explicit.
        fieldAccessor = null;
        methodAccessor = null;
    }

//     private static Stream<Arguments> fieldAccessorProvider() throws NoSuchFieldException {
//         return Stream.of(Arguments.of("Field accessor for ordinary private field should be false", Sample.class.getDeclaredField("value"), "sample_value"), Arguments.of("Field accessor for static final field should be false", Sample.class.getDeclaredField("CONST"), "sample_CONST"), Arguments.of("Field accessor for private field should be false", Sample.class.getDeclaredField("hidden"), "sample_hidden"));
//     }

//     private static Stream<Arguments> methodAccessorProvider() throws NoSuchFieldException {
//         return Stream.of(Arguments.of("Method accessor for public instance getter should be true", Sample.class.getDeclaredField("value"), "getValue", "sample_getValue"), Arguments.of("Method accessor for private method should be true", Sample.class.getDeclaredField("value"), "secret", "sample_secret"), Arguments.of("Method accessor for static method should be true", Sample.class.getDeclaredField("value"), "staticMethod", "sample_staticMethod"));
//     }

    /**
     * Creates an accessor that works directly with a {@link Field}.
     *
     * @param field the field to be accessed; must not be {@code null}
     * @param uniqueName a unique identifier for the accessor; must not be {@code null}
     * @return a new {@link Accessor} representing the supplied field
     * @throws IllegalArgumentException if {@code field} or {@code uniqueName} is {@code null}
     */
//     public static Accessor createFieldAccessor(Field field, String uniqueName) {
//         if (field == null) {
//             throw new IllegalArgumentException("field must not be null");
//         }
//         if (uniqueName == null) {
//             throw new IllegalArgumentException("uniqueName must not be null");
//         }
//         // Ensure we can access the field even if it is private.
//         field.setAccessible(true);
//         return new Accessor(field, null, false, uniqueName);
//     }

    /**
     * Creates an accessor that works via a {@link Method}.
     *
     * @param field the field that the method is logically associated with; must not be {@code null}
     * @param methodName name of the method; must not be {@code null} or empty
     * @param uniqueName a unique identifier for the accessor; must not be {@code null}
     * @return a new {@link Accessor} representing the supplied method
     * @throws IllegalArgumentException if any argument is {@code null} (or empty for {@code methodName})
     * @throws NoSuchMethodException   if the method cannot be found on the declaring class of {@code field}
     */
//     public static Accessor createMethodAccessor(Field field, String methodName, String uniqueName) throws NoSuchMethodException {
//         if (field == null) {
//             throw new IllegalArgumentException("field must not be null");
//         }
//         if (methodName == null) {
//             throw new IllegalArgumentException("methodName must not be null");
//         }
//         if (methodName.isEmpty()) {
//             throw new IllegalArgumentException("methodName must not be empty");
//         }
//         if (uniqueName == null) {
//             throw new IllegalArgumentException("uniqueName must not be null");
//         }
//         // Look for a no‑arg method with the given name on the class that declares the field.
//         Class<?> declaringClass = field.getDeclaringClass();
//         Method method = declaringClass.getDeclaredMethod(methodName);
//         method.setAccessible(true);
//         return new Accessor(null, method, true, uniqueName);
//     }

    /**
     * @return {@code true} if this accessor was created via {@link #createMethodAccessor},
     *         {@code false} if it was created via {@link #createFieldAccessor}.
     */
//     public boolean isMethod() {
//         return methodAccessor;
//     }

    public Field getField() {
        return field;
    }

    public Method getMethod() {
        return method;
    }

    public String getUniqueName() {
        return uniqueName;
    }

//     @Test
    void isMethod_returnsFalse_forFieldAccessor() {
        // GIVEN – fieldAccessor created in @BeforeEach
        // WHEN
        boolean result = fieldAccessor.isMethod();
        // THEN
//         assertFalse(result, "Field accessor should report isMethod == false");
    }

//     @Test
    void isMethod_returnsTrue_forMethodAccessor() {
        // GIVEN – methodAccessor created in @BeforeEach
        // WHEN
        boolean result = methodAccessor.isMethod();
        // THEN
//         assertTrue(result, "Method accessor should report isMethod == true");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("fieldAccessorProvider")
//     void fieldAccessor_isMethod_alwaysFalse(String description, Field field, String uniqueName) throws Exception {
//         // GIVEN a field accessor built from the supplied field
//         Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
//         // WHEN
//         boolean result = accessor.isMethod();
//         // THEN
//         assertFalse(result, description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("methodAccessorProvider")
//     void methodAccessor_isMethod_alwaysTrue(String description, Field field, String methodName, String uniqueName) throws Exception {
//         // GIVEN a method accessor built from the supplied field and method name
//         Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueName);
//         // WHEN
//         boolean result = accessor.isMethod();
//         // THEN
//         assertTrue(result, description);
//     }

//     @Test
//     void createFieldAccessor_nullField_throwsIllegalArgumentException() {
//         // GIVEN a null Field argument
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> Accessor.createFieldAccessor(null, "sample_null"), "Creating a field accessor with a null Field must throw IllegalArgumentException");
//     }

//     @Test
//     void createFieldAccessor_nullUniqueName_throwsIllegalArgumentException() throws NoSuchFieldException {
//         // GIVEN a valid Field but a null unique name
//         Field field = Sample.class.getDeclaredField("value");
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> Accessor.createFieldAccessor(field, null), "Creating a field accessor with a null uniqueFieldName must throw IllegalArgumentException");
//     }

//     @Test
//     void createMethodAccessor_nullField_throwsIllegalArgumentException() {
//         // GIVEN a null Field argument
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(null, "getValue", "sample_getValue"), "Creating a method accessor with a null Field must throw IllegalArgumentException");
//     }

//     @Test
//     void createMethodAccessor_nullMethodName_throwsIllegalArgumentException() throws NoSuchFieldException {
//         // GIVEN a valid Field but a null method name
//         Field field = Sample.class.getDeclaredField("value");
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(field, null, "sample_nullMethod"), "Creating a method accessor with a null methodName must throw IllegalArgumentException");
//     }

//     @Test
//     void createMethodAccessor_emptyMethodName_throwsIllegalArgumentException() throws NoSuchFieldException {
//         // GIVEN a valid Field but an empty method name
//         Field field = Sample.class.getDeclaredField("value");
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(field, "", "sample_emptyMethod"), "Creating a method accessor with an empty methodName must throw IllegalArgumentException");
//     }

//     @Test
//     void createMethodAccessor_nonExistentMethod_throwsNoSuchMethodException() throws NoSuchFieldException {
//         // GIVEN a valid Field and a method name that does not exist in Sample
//         Field field = Sample.class.getDeclaredField("value");
//         // WHEN / THEN
//         assertThrows(NoSuchMethodException.class, () -> Accessor.createMethodAccessor(field, "doesNotExist", "sample_missingMethod"), "Creating a method accessor for a non‑existent method must throw NoSuchMethodException");
//     }

//     @Test
//     void createMethodAccessor_nullUniqueName_throwsIllegalArgumentException() throws NoSuchFieldException {
//         // GIVEN a valid Field and method name but a null unique field name
//         Field field = Sample.class.getDeclaredField("value");
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> Accessor.createMethodAccessor(field, "getValue", null), "Creating a method accessor with a null uniqueFieldName must throw IllegalArgumentException");
//     }

    @Override
    public String toString() {
        return "Accessor{" + "field=" + field + ", method=" + method + ", methodAccessor=" + methodAccessor + ", uniqueName='" + uniqueName + '\'' + '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(field, method, methodAccessor, uniqueName);
    }

//     @Override
//     public boolean equals(Object obj) {
//         if (this == obj)
//             return true;
//         if (!(obj instanceof Accessor))
//             return false;
//         Accessor other = (Accessor) obj;
//         return methodAccessor == other.methodAccessor && Objects.equals(field, other.field) && Objects.equals(method, other.method) && Objects.equals(uniqueName, other.uniqueName);
//     }
}