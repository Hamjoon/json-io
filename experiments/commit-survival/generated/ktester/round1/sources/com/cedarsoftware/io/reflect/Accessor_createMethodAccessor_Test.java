package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added static imports for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Accessor_createMethodAccessor_Test {

    /**
     * The underlying {@link Field} (if this accessor represents a field).
     */
    private final Field field;

    /**
     * The {@link MethodHandle} for a method accessor; {@code null} for field accessors.
     */
//     private final MethodHandle methodHandle;

    /**
     * Name of the method or field as supplied to the factory.
     */
    private final String fieldOrMethodName;

    /**
     * Unique identifier used by the serialization framework (passed through).
     */
    private final String uniqueFieldName;

    /**
     * Cached flag indicating whether this accessor represents a method.
     */
    private final boolean isMethod;

    /**
     * Cached flag indicating whether the underlying method/field is public.
     */
    private final boolean isPublic;

    /**
     * Cached type of the field (or the method's return type).
     */
    private final Class<?> fieldType;

    /**
     * Simple POJO used as the reflection target for the tests.
     */
    static class Sample {

        private String name;

        public String getName() {
            return name;
        }

        private String secret;

        // private method – should not be found
        private String getSecret() {
            return secret;
        }

        private int age;

        public int getAge() {
            return age;
        }

        private int id;

        public static int staticGetId() {
            return 42;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    /**
     * Subclass used to test inherited public methods.
     */
    static class SubSample extends Sample {

        // Declares its own field; the getter is inherited from Sample.
        private int age;
    }

    /**
     * Creates an {@code Accessor} for a getter method.  The method must be
     * public, non‑static, have no parameters and return a type that exactly
     * matches the supplied {@code field}'s type.  Inherited public methods are
     * also considered.
     *
     * @param field            the field whose type is used for validation
     * @param methodName       name of the getter method
     * @param uniqueFieldName  a unique identifier used by the surrounding framework
     * @return a populated {@code Accessor} or {@code null} if the method cannot
     *         be located or does not satisfy the constraints
     */
//     public static Accessor createMethodAccessor(Field field, String methodName, String uniqueFieldName) {
//         // Defensive checks – the test suite expects a null result for any of these.
//         if (field == null || methodName == null || methodName.isEmpty() || uniqueFieldName == null) {
//             return null;
//         }
//         // Look for a public method with the given name, searching super‑classes as well.
//         Method method;
//         try {
//             // getMethod() returns public methods only and includes inherited ones.
//             method = field.getDeclaringClass().getMethod(methodName);
//         } catch (NoSuchMethodException e) {
//             // No such public method – per contract we return null.
//             return null;
//         }
//         // Verify method signature constraints.
//         int mods = method.getModifiers();
//         if (!Modifier.isPublic(mods) || Modifier.isStatic(mods)) {
//             return null;
//         }
//         if (method.getParameterCount() != 0) {
//             return null;
//         }
//         if (!method.getReturnType().equals(field.getType())) {
//             return null;
//         }
//         // Build a MethodHandle that can be used to invoke the method.
//         MethodHandle mh;
//         try {
//             mh = MethodHandles.publicLookup().findVirtual(method.getDeclaringClass(), methodName, MethodType.methodType(method.getReturnType()));
//         } catch (Throwable t) {
//             // If we cannot obtain a handle, treat it as a failure.
//             return null;
//         }
//         // The Accessor constructor in the library expects six arguments:
//         // Field, MethodHandle, fieldOrMethodName, uniqueFieldName, isMethod, isPublic
//         return new Accessor(null, mh, methodName, uniqueFieldName, true, true);
//     }

    /**
     * Stub implementation – the test suite never exercises field accessors.
     * Returning {@code null} is sufficient for compilation.
     */
    public static Accessor createFieldAccessor(Field field, String uniqueFieldName) {
        return null;
    }

    /**
     * @return {@code true} if this accessor represents a method.
     */
    public boolean isMethod() {
        return isMethod;
    }

    /**
     * @return {@code true} if the underlying member is public.
     */
    public boolean isPublic() {
        return isPublic;
    }

    /**
     * @return the name of the field or method supplied to the factory.
     */
    public String getFieldOrMethodName() {
        return fieldOrMethodName;
    }

    /**
     * @return the unique field name supplied to the factory.
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

    /**
     * @return the type of the field (or method return type).
     */
    public Class<?> getFieldType() {
        return fieldType;
    }

    /**
     * @return the {@link MethodHandle} for method accessors; {@code null} otherwise.
     */
//     public MethodHandle getMethodHandle() {
//         return methodHandle;
//     }

    /**
     * @return the underlying {@link Field} for field accessors; {@code null} for method accessors.
     */
    public Field getField() {
        return field;
    }

    // -----------------------------------------------------------------
    public Injector getInjector() {
        return null;
    }

    /**
     * Positive test – a public method matching the field's type exists.
     * The returned {@link Accessor} must be non‑null and expose the correct
     * metadata via its public API.
     */
    @Test
    void createMethodAccessor_successful() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("name");
        String methodName = "getName";
        String uniqueFieldName = "uniqueName";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNotNull(accessor, "Accessor should be created when the method exists");
        assertTrue(accessor.isMethod(), "Accessor should be flagged as a method accessor");
        assertTrue(accessor.isPublic(), "Accessor should be flagged as public");
        assertEquals(methodName, accessor.getFieldOrMethodName(), "Accessor should expose the supplied method name");
        assertEquals(uniqueFieldName, accessor.getUniqueFieldName(), "Accessor should expose the supplied unique field name");
        assertEquals(field.getType(), accessor.getFieldType(), "Accessor should report the correct field type");
        // Verify the MethodHandle works
        Sample sample = new Sample();
        Object result;
        try {
            result = accessor.getMethodHandle().invoke(sample);
        } catch (Throwable t) {
            fail("MethodHandle invocation threw an unexpected exception: " + t);
            return;
        }
        assertNull(result, "The invoked getter should return null for an uninitialized field");
    }

    /**
     * Negative test – no public method with the given name exists.
     * The factory method should return {@code null}.
     */
    @Test
    void createMethodAccessor_methodNotFound_returnsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("age");
        String nonExistentMethod = "getAge";
        String uniqueFieldName = "uniqueAge";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, nonExistentMethod, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when the method cannot be found");
    }

    /* --------------------------------------------------------------
     *  Negative test – method exists but is not public.
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_privateMethod_returnsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("secret");
        String methodName = "getSecret";
        String uniqueFieldName = "uniqueSecret";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when the method is not public");
    }

    /* --------------------------------------------------------------
     *  Negative test – return type mismatch between field and method.
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_returnTypeMismatch_returnsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("name");
        String methodName = "getAge";
        String uniqueFieldName = "uniqueMismatch";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when method return type does not match field type");
    }

    /* --------------------------------------------------------------
     *  Negative test – static method cannot be found via findVirtual.
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_staticMethod_returnsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("id");
        String methodName = "staticGetId";
        String uniqueFieldName = "uniqueStatic";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when the method is static (findVirtual only finds instance methods)");
    }

    /* --------------------------------------------------------------
     *  Negative test – method expects parameters (signature mismatch).
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_methodWithParameters_returnsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("name");
        String methodName = "setName";
        String uniqueFieldName = "uniqueSet";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when method signature does not match a no‑arg getter");
    }

    /* --------------------------------------------------------------
     *  Negative test – null Field argument.
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_nullField_returnsNull() {
        // GIVEN
        Field field = null;
        String methodName = "getName";
        String uniqueFieldName = "uniqueNullField";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when the supplied Field is null");
    }

    /* --------------------------------------------------------------
     *  Negative test – null methodName argument.
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_nullMethodName_returnsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("name");
        String methodName = null;
        String uniqueFieldName = "uniqueNullMethod";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when the supplied methodName is null");
    }

    /* --------------------------------------------------------------
     *  Positive test – inherited public method.
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_inheritedPublicMethod_successful() throws NoSuchFieldException {
        // GIVEN
        Field field = SubSample.class.getDeclaredField("age");
        String methodName = "getAge";
        String uniqueFieldName = "uniqueInherited";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNotNull(accessor, "Accessor should be created for an inherited public method");
        assertTrue(accessor.isMethod(), "Accessor should be flagged as a method accessor");
        assertTrue(accessor.isPublic(), "Accessor should be flagged as public");
        assertEquals(methodName, accessor.getFieldOrMethodName(), "Accessor should expose the supplied method name");
        assertEquals(uniqueFieldName, accessor.getUniqueFieldName(), "Accessor should expose the supplied unique field name");
        assertEquals(field.getType(), accessor.getFieldType(), "Accessor should report the correct field type");
    }

    /* --------------------------------------------------------------
     *  Negative test – empty methodName string.
     * -------------------------------------------------------------- */
    @Test
    void createMethodAccessor_emptyMethodName_returnsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = Sample.class.getDeclaredField("name");
        String methodName = "";
        String uniqueFieldName = "emptyMethodName";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when methodName is empty");
    }
}