package com.cedarsoftware.io.reflect;

import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.invoke.MethodHandle;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorTest {

    /* -------------------------------------------------------------
     * Helper classes used in the tests
     * ------------------------------------------------------------- */
    public static class SimpleClass {
        public int publicInt = 42;
        private String privateString = "secret";
        // method that returns the value of publicInt
        public int getPublicInt() { return publicInt; }
        // method that throws an exception deliberately
        public String getThrowing() { throw new RuntimeException("boom"); }
    }

    // Package‑private class with a private field – this will cause IllegalAccessException
    static class PackagePrivate {
        private double hidden = 3.14;
    }

    // Class with a method that matches a field but is not public – createMethodAccessor should fail
    static class NonPublicMethod {
        int value = 7;
        protected int getValue() { return value; }
    }

    /* -------------------------------------------------------------
     * Tests for createFieldAccessor
     * ------------------------------------------------------------- */
    @Test
    public void testCreateFieldAccessor_publicField_hasMethodHandle() throws NoSuchFieldException {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "pubInt");

        assertNotNull("MethodHandle should be created for public field", accessor.getMethodHandle());
        assertFalse("isMethod should be false for field accessor", accessor.isMethod());
        assertEquals("unique field name must be preserved", "pubInt", accessor.getUniqueFieldName());
        assertEquals("fieldOrMethodName must be the field name", "publicInt", accessor.getFieldOrMethodName());
        assertTrue("isPublic should reflect the field's modifiers", accessor.isPublic());
    }

    @Test
    public void testCreateFieldAccessor_privateField_fallbackToNullHandle() throws NoSuchFieldException {
        Field field = PackagePrivate.class.getDeclaredField("hidden");
        Accessor accessor = Accessor.createFieldAccessor(field, "hiddenField");

        // Because the field is private in a different class, the lookup should fail and methodHandle be null
        assertNull("MethodHandle should be null when IllegalAccessException occurs", accessor.getMethodHandle());
        assertFalse("isMethod should be false for field accessor", accessor.isMethod());
        assertEquals("unique field name must be preserved", "hiddenField", accessor.getUniqueFieldName());
        assertEquals("fieldOrMethodName must be the field name", "hidden", accessor.getFieldOrMethodName());
        assertFalse("isPublic should be false for private field", accessor.isPublic());
    }

    /* -------------------------------------------------------------
     * Tests for createMethodAccessor
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMethodAccessor_successful() throws NoSuchFieldException {
        Field dummy = SimpleClass.class.getField("publicInt"); // the field type is int, matches method return type
        Accessor accessor = Accessor.createMethodAccessor(dummy, "getPublicInt", "methodAccessor");

        assertNotNull("Accessor should be created when method exists", accessor);
        assertNotNull("MethodHandle must be non‑null for a successful lookup", accessor.getMethodHandle());
        assertTrue("isMethod must be true for method accessor", accessor.isMethod());
        assertEquals("fieldOrMethodName must be the method name", "getPublicInt", accessor.getFieldOrMethodName());
        assertTrue("isPublic should be true for a public method", accessor.isPublic());
    }

    @Test
    public void testCreateMethodAccessor_methodNotFound_returnsNull() throws NoSuchFieldException {
        Field dummy = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(dummy, "nonExistingMethod", "noAccessor");

        assertNull("When the method cannot be found, null should be returned", accessor);
    }

    @Test
    public void testCreateMethodAccessor_nonPublicMethod_returnsNull() throws NoSuchFieldException {
        Field dummy = NonPublicMethod.class.getDeclaredField("value");
        Accessor accessor = Accessor.createMethodAccessor(dummy, "getValue", "nonPublic");

        assertNull("Lookup of a non‑public method via publicLookup should fail", accessor);
    }

    /* -------------------------------------------------------------
     * Tests for retrieve()
     * ------------------------------------------------------------- */
    @Test
    public void testRetrieve_usingMethodHandle_success() throws NoSuchFieldException {
        SimpleClass obj = new SimpleClass(); // publicInt = 42
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPublicInt", "methodAcc");

        Object result = accessor.retrieve(obj);
        assertEquals("MethodHandle should invoke the method and return its value", 42, result);
    }

    @Test
    public void testRetrieve_methodHandleThrows_fallbackToField() throws NoSuchFieldException, IllegalAccessException {
        SimpleClass obj = new SimpleClass();
        // Ensure the field contains a known value
        Field field = SimpleClass.class.getDeclaredField("privateString");
        field.setAccessible(true);
        field.set(obj, "fallbackValue");

        // Create method accessor that points to a method that always throws
        Accessor accessor = Accessor.createMethodAccessor(field, "getThrowing", "throwingAcc");

        // retrieve should catch the throwable and return field value instead
        Object result = accessor.retrieve(obj);
        assertEquals("When methodHandle throws, retrieve should fallback to field.get()", "fallbackValue", result);
    }

    @Test
    public void testRetrieve_fieldAccessor_success() throws NoSuchFieldException {
        SimpleClass obj = new SimpleClass();
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "pubIntAcc");

        Object result = accessor.retrieve(obj);
        assertEquals("Field accessor should return the value of the field", 42, result);
    }

    @Test
    public void testRetrieve_nullTarget_returnsNull() throws NoSuchFieldException {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "nullTarget");

        // Passing null as the target object should cause a NullPointerException inside field.get()
        // retrieve must swallow it and return null.
        assertNull("retrieve(null) must return null on failure", accessor.retrieve(null));
    }

    /* -------------------------------------------------------------
     * Tests for simple getter methods
     * ------------------------------------------------------------- */
    @Test
    public void testSimpleGetters() throws NoSuchFieldException {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueName");

        // getMethodHandle already tested, but we verify it matches the internal state
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh);

        assertFalse(accessor.isMethod());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(SimpleClass.class, accessor.getDeclaringClass());

        Type generic = accessor.getGenericType();
        assertThat("Generic type should be equal to the field's generic type", generic, instanceOf(Class.class));
        assertEquals(int.class, generic);

        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals("uniqueName", accessor.getUniqueFieldName());
        assertEquals("publicInt", accessor.getFieldOrMethodName());
        assertTrue(accessor.isPublic());
    }
}
