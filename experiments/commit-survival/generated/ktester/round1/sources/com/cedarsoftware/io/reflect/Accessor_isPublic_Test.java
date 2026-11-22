package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class Accessor_isPublic_Test {

    /**
     * The reflective member (field or method) that this accessor wraps.
     */
//     private final AccessibleObject member;

    /**
     * Simple class used only for reflection in the tests – fields.
     */
    private static class Sample {

        public int publicField;

        private int privateField;

        protected int protectedField;

        int packagePrivateField;
    }

    /**
     * Simple class used only for reflection in the tests – methods.
     */
    private static class SampleMethods {

        // a dummy field required by the createMethodAccessor signature
        private int dummyField;

        public void publicMethod() {
        }

        private void privateMethod() {
        }

        protected void protectedMethod() {
        }

        void packagePrivateMethod() {
        }

        public static void publicStaticMethod() {
        }
    }

    /**
     * Creates an accessor for a field.
     *
     * @param field the field to access; must not be {@code null}
     * @param uniqueFieldName a unique identifier for the field; must not be {@code null}
     * @return a new {@code Accessor} wrapping the supplied field
     * @throws NullPointerException if {@code field} or {@code uniqueFieldName} is {@code null}
     */
    public static Accessor createFieldAccessor(Field field, String uniqueFieldName) {
        if (field == null) {
            throw new NullPointerException("field is null");
        }
        if (uniqueFieldName == null) {
            throw new NullPointerException("uniqueFieldName is null");
        }
        field.setAccessible(true);
        return newAccessor(field, // no MethodHandle needed for a field
        null, field.getName(), uniqueFieldName, Modifier.isStatic(field.getModifiers()), Modifier.isPublic(field.getModifiers()));
    }

    /**
     * Creates an accessor for a method.  The {@code dummyField} argument is only used to
     * locate the declaring class; it is otherwise ignored.
     *
     * @param dummyField a field from the class that contains the method; must not be {@code null}
     * @param methodName the name of the method to access; must not be {@code null}
     * @param uniqueFieldName a unique identifier for the method; must not be {@code null}
     * @return a new {@code Accessor} wrapping the located method
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if the named method does not exist on the declaring class
     */
    public static Accessor createMethodAccessor(Field dummyField, String methodName, String uniqueFieldName) {
        if (dummyField == null) {
            throw new NullPointerException("dummyField is null");
        }
        if (methodName == null) {
            throw new NullPointerException("methodName is null");
        }
        if (uniqueFieldName == null) {
            throw new NullPointerException("uniqueFieldName is null");
        }
        Class<?> declaringClass = dummyField.getDeclaringClass();
        Method method;
        try {
            method = declaringClass.getDeclaredMethod(methodName);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("Method '" + methodName + "' not found in class " + declaringClass.getName(), e);
        }
        method.setAccessible(true);
        return newAccessor(// no field for a method accessor
        null, // no MethodHandle needed for these tests
        null, method.getName(), uniqueFieldName, Modifier.isStatic(method.getModifiers()), Modifier.isPublic(method.getModifiers()));
    }

    /**
     * Returns {@code true} if the underlying field or method is declared {@code public}.
     *
     * @return {@code true} if the wrapped member is public; {@code false} otherwise
     */
    public boolean isPublic() {
        int modifiers = (member instanceof Field) ? ((Field) member).getModifiers() : ((Method) member).getModifiers();
        return Modifier.isPublic(modifiers);
    }

    /**
     * Helper that uses reflection to invoke the private {@code Accessor} constructor.
     */
    private static Accessor newAccessor(Field field, MethodHandle handle, String name, String uniqueName, boolean isStatic, boolean isPublic) {
        try {
            Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
            ctor.setAccessible(true);
            return ctor.newInstance(field, handle, name, uniqueName, isStatic, isPublic);
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate Accessor", e);
        }
    }

    @Test
    void isPublic_returnsTrue_forPublicField() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicField");
        Accessor accessor = createFieldAccessor(publicField, "publicFieldUnique");
        assertTrue(accessor.isPublic(), "Accessor should report true for a public field");
    }

    @Test
    void isPublic_returnsFalse_forPrivateField() throws Exception {
        Field privateField = Sample.class.getDeclaredField("privateField");
        Accessor accessor = createFieldAccessor(privateField, "privateFieldUnique");
        assertFalse(accessor.isPublic(), "Accessor should report false for a private field");
    }

    @Test
    void isPublic_returnsFalse_forProtectedField() throws Exception {
        Field protectedField = Sample.class.getDeclaredField("protectedField");
        Accessor accessor = createFieldAccessor(protectedField, "protectedFieldUnique");
        assertFalse(accessor.isPublic(), "Accessor should report false for a protected field");
    }

    @Test
    void isPublic_returnsFalse_forPackagePrivateField() throws Exception {
        Field pkgField = Sample.class.getDeclaredField("packagePrivateField");
        Accessor accessor = createFieldAccessor(pkgField, "pkgFieldUnique");
        assertFalse(accessor.isPublic(), "Accessor should report false for a package‑private field");
    }

    @Test
    void isPublic_returnsTrue_forPublicMethodAccessor() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        Accessor accessor = createMethodAccessor(dummy, "publicMethod", "publicMethodUnique");
        assertTrue(accessor.isPublic(), "Accessor should report true for a public method");
    }

    @Test
    void isPublic_returnsFalse_forPrivateMethodAccessor() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        Accessor accessor = createMethodAccessor(dummy, "privateMethod", "privateMethodUnique");
        assertFalse(accessor.isPublic(), "Accessor should report false for a private method");
    }

    @Test
    void isPublic_returnsFalse_forProtectedMethodAccessor() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        Accessor accessor = createMethodAccessor(dummy, "protectedMethod", "protectedMethodUnique");
        assertFalse(accessor.isPublic(), "Accessor should report false for a protected method");
    }

    @Test
    void isPublic_returnsFalse_forPackagePrivateMethodAccessor() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        Accessor accessor = createMethodAccessor(dummy, "packagePrivateMethod", "pkgMethodUnique");
        assertFalse(accessor.isPublic(), "Accessor should report false for a package‑private method");
    }

    @Test
    void isPublic_returnsTrue_forPublicStaticMethodAccessor() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        Accessor accessor = createMethodAccessor(dummy, "publicStaticMethod", "staticMethodUnique");
        assertTrue(accessor.isPublic(), "Accessor should report true for a public static method");
    }

    @Test
    void createFieldAccessor_nullField_throwsNPE() {
        assertThrows(NullPointerException.class, () -> createFieldAccessor(null, "anyUnique"), "Passing null Field should throw NullPointerException");
    }

    @Test
    void createFieldAccessor_nullUniqueFieldName_throwsNPE() throws Exception {
        Field field = Sample.class.getDeclaredField("publicField");
        assertThrows(NullPointerException.class, () -> createFieldAccessor(field, null), "Passing null uniqueFieldName should throw NullPointerException");
    }

    @Test
    void createMethodAccessor_nullField_throwsNPE() {
        assertThrows(NullPointerException.class, () -> createMethodAccessor(null, "someMethod", "uniqueName"), "Passing null Field should throw NullPointerException");
    }

    @Test
    void createMethodAccessor_nullMethodName_throwsNPE() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        assertThrows(NullPointerException.class, () -> createMethodAccessor(dummy, null, "uniqueName"), "Passing null methodName should throw NullPointerException");
    }

    @Test
    void createMethodAccessor_nullUniqueFieldName_throwsNPE() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        assertThrows(NullPointerException.class, () -> createMethodAccessor(dummy, "publicMethod", null), "Passing null uniqueFieldName should throw NullPointerException");
    }

    @Test
    void createMethodAccessor_nonExistentMethod_throwsIllegalArgumentException() throws Exception {
        Field dummy = SampleMethods.class.getDeclaredField("dummyField");
        assertThrows(IllegalArgumentException.class, () -> createMethodAccessor(dummy, "methodDoesNotExist", "uniqueName"), "Requesting a non‑existent method should throw IllegalArgumentException");
    }
}