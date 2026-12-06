package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Accessor_createMethodAccessor_Test {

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
     * Positive test – a public method matching the field's type exists.
     * The returned {@link Accessor} must be non‑null and expose the correct
     * metadata via its public API.
     */
    @Test
    void createMethodAccessor_successful() throws NoSuchFieldException {
        // GIVEN
        // field of type String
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
        MethodHandle handle = accessor.getMethodHandle();
        assertNotNull(handle, "MethodHandle should be non‑null for a valid accessor");
        // Verify that the MethodHandle can actually invoke the method on a Sample instance.
        Sample sample = new Sample();
        // Use the handle to call getName (which returns null for a freshly constructed Sample).
        Object result = null;
        try {
            result = handle.invoke(sample);
        } catch (Throwable t) {
            fail("MethodHandle invocation threw an unexpected exception: " + t);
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
        // field of type int
        Field field = Sample.class.getDeclaredField("age");
        // No such method in Sample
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
        // private method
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
        // String
        Field field = Sample.class.getDeclaredField("name");
        // returns int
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
        // int
        Field field = Sample.class.getDeclaredField("id");
        // static method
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
        // String
        Field field = Sample.class.getDeclaredField("name");
        // void setName(String)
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
        // declared in SubSample
        Field field = SubSample.class.getDeclaredField("age");
        // inherited from Sample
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
        // empty string
        String methodName = "";
        String uniqueFieldName = "emptyMethodName";
        // WHEN
        Accessor accessor = Accessor.createMethodAccessor(field, methodName, uniqueFieldName);
        // THEN
        assertNull(accessor, "Accessor should be null when methodName is empty");
    }
}
