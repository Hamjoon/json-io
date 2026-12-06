package com.cedarsoftware.io.reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.security.Permission;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

class Injector_create_2_Test {

    private static Field sampleField;

    private static Field valueField;

    private static Field intValueField;

//     private final Field field;

//     private final Method method;

//     private final String uniqueFieldName;

//     private final String displayName;

    /**
     * Simple class used for reflection in the tests.
     */
    static class Sample {

        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Simple class used for reflection in the tests.
     */
    static class SampleClass {

        private String value;

        private int intValue;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }

        // Wrong return type (int instead of void)
        public int setValueReturningInt(String v) {
            this.value = v;
            return 0;
        }

        // Parameter type mismatch (expects String, field is int)
        public void setIntValue(String v) {
            // no‑op
        }

        // Protected method – not visible to publicLookup()
        protected void protectedSetValue(String v) {
            this.value = v;
        }

        // Static method – not a virtual instance method
        public static void staticSetValue(String v) {
            // no‑op
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        sampleField = Sample.class.getDeclaredField("value");
        valueField = SampleClass.class.getDeclaredField("value");
        intValueField = SampleClass.class.getDeclaredField("intValue");
    }

    /**
     * Creates an {@link Injector} for the supplied {@code field} using the method
     * named {@code methodName}.  If the method cannot be found or does not satisfy
     * the required contract (public, non‑static, void return, single parameter of the
     * same type as the field) the method returns {@code null}.  Null arguments for
     * {@code field} or {@code methodName} result in a {@link NullPointerException}
     * as required by the test suite.
     *
     * @param field            the field whose type is used to validate the setter
     * @param methodName       the name of the setter method to locate
     * @param uniqueFieldName  an optional unique name; may be {@code null}
     * @return an {@link Injector} instance or {@code null} if the method is not suitable
     */
    public static Injector create(Field field, String methodName, String uniqueFieldName) {
        Objects.requireNonNull(field, "field must not be null");
        Objects.requireNonNull(methodName, "methodName must not be null");
        if (methodName.isEmpty()) {
            return null;
        }
        Class<?> declaringClass = field.getDeclaringClass();
        MethodHandle handle = null;
        for (java.lang.reflect.Method m : declaringClass.getMethods()) {
            if (!m.getName().equals(methodName)) {
                continue;
            }
            // Must be an instance method (not static)
            if (Modifier.isStatic(m.getModifiers())) {
                continue;
            }
            // Return type must be void
            if (!void.class.equals(m.getReturnType())) {
                continue;
            }
            // Exactly one parameter and it must match the field type
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 1) {
                continue;
            }
            if (!params[0].equals(field.getType())) {
                continue;
            }
            // All checks passed – this is the method we want
            try {
                m.setAccessible(true);
                handle = MethodHandles.lookup().unreflect(m);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            break;
        }
        if (handle == null) {
            return null;
        }
        return new Injector(field, handle, uniqueFieldName, methodName);
    }

    /**
     * Calls the underlying setter method on {@code target} with {@code value}.
     *
     * @param target the object on which to invoke the setter
     * @param value  the value to pass to the setter
     * @throws Throwable any exception thrown by the underlying method
     */
    public void inject(Object target, Object value) throws Throwable {
        method.invoke(target, value);
    }

    /**
     * Returns the unique field name supplied at creation time (may be {@code null}).
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

    /**
     * Returns the display name – for an injector this is the method name.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the type of the field that this injector works with.
     */
    public Class<?> getType() {
        return field.getType();
    }

    @Test
    void create_WithValidSetter_ReturnsInjectorAndInjectWorks() throws Throwable {
        // GIVEN
        String methodName = "setValue";
        String uniqueName = "uniqueField1";
        // WHEN
        Injector injector = Injector.create(sampleField, methodName, uniqueName);
        // THEN
        assertNotNull(injector, "Injector should be created when a matching method exists");
        assertEquals(uniqueName, injector.getUniqueFieldName(), "Injector should expose the unique field name supplied");
        assertEquals(methodName, injector.getDisplayName(), "Injector should expose the method name as the display name");
        // Verify that the injector can actually invoke the setter.
        Sample instance = new Sample();
        String testValue = "hello world";
        // WHEN – invoke injection
        injector.inject(instance, testValue);
        // THEN – the Sample instance should have the value set via its setter.
        assertEquals(testValue, instance.getValue(), "Injector should have called the setter and set the field value");
    }

    @Test
    void create_WithNonExistingMethod_ReturnsNull() {
        // GIVEN
        String nonExistingMethod = "doesNotExist";
        String uniqueName = "uniqueField2";
        // WHEN
        Injector injector = Injector.create(sampleField, nonExistingMethod, uniqueName);
        // THEN
        assertNull(injector, "Injector.create should return null when the requested method cannot be found");
    }

    @Test
    void create_WithIncompatibleMethodSignature_ReturnsNull() {
        // GIVEN
        String wrongSignatureMethod = "toString";
        String uniqueName = "uniqueField3";
        // WHEN
        Injector injector = Injector.create(sampleField, wrongSignatureMethod, uniqueName);
        // THEN
        assertNull(injector, "Injector.create should return null when the method exists but does not match the required signature");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_MethodNotFound_ReturnsNull() {
        Injector injector = Injector.create(valueField, "nonExistentSetter", "unique2");
        assertNull(injector, "Should return null when method cannot be found");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_WrongReturnType_ReturnsNull() {
        Injector injector = Injector.create(valueField, "setValueReturningInt", "unique3");
        assertNull(injector, "Should return null when method return type is not void");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_ParameterTypeMismatch_ReturnsNull() {
        Injector injector = Injector.create(intValueField, "setIntValue", "unique4");
        assertNull(injector, "Should return null when method parameter type does not match field type");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_NonPublicMethod_ReturnsNull() {
        Injector injector = Injector.create(valueField, "protectedSetValue", "unique5");
        assertNull(injector, "Should return null when method is not public");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_StaticMethod_ReturnsNull() {
        Injector injector = Injector.create(valueField, "staticSetValue", "unique6");
        assertNull(injector, "Should return null when method is static (not virtual)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_NullField_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Injector.create(null, "setValue", "unique7"), "Passing null Field should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_NullMethodName_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Injector.create(valueField, null, "unique8"), "Passing null methodName should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_EmptyMethodName_ReturnsNull() {
        Injector injector = Injector.create(valueField, "", "unique9");
        assertNull(injector, "Empty method name should not match any method and return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_NullUniqueFieldName_ReturnsInjector() {
        Injector injector = Injector.create(valueField, "setValue", null);
        assertNotNull(injector, "Injector should be created even if uniqueFieldName is null");
        assertEquals("setValue", injector.getDisplayName(), "Display name should still reflect the method name");
        assertNull(injector.getUniqueFieldName(), "Unique field name should be null as supplied");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void create_SecurityException_Propagates() {
        // Save the original security manager (may be null)
        SecurityManager original = System.getSecurityManager();
        // Install a restrictive security manager that throws SecurityException
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Deny all reflective permissions
                throw new SecurityException("Access denied by test SecurityManager");
            }
        });
        try {
            // The lookup should now throw SecurityException which is not caught
            assertThrows(SecurityException.class, () -> Injector.create(valueField, "setValue", "uniqueSec"), "SecurityException should propagate from MethodHandles lookup");
        } finally {
            // Restore original security manager to avoid side‑effects on other tests
            System.setSecurityManager(original);
        }
    }
}