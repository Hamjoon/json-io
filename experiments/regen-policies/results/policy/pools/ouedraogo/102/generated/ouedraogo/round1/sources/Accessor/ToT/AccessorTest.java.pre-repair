package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AccessorTest {

    /* --------------------------------------------------------------
     * Helper classes used by the tests
     * -------------------------------------------------------------- */
    public static class SimpleClass {
        public int publicInt = 10;
        private String privateString = "secret";

        public int getPublicInt() {
            return publicInt;
        }

        public String getPrivateString() {
            return privateString;
        }

        // Method that deliberately throws an exception – used to test the fallback path.
        public int badGetter() {
            throw new IllegalStateException("bad");
        }
    }

    // A class in the same package but with a private field – used to force
    // IllegalAccessException when trying to create a MethodHandle via
    // MethodHandles.lookup().unreflectGetter(...).
    public static class ClassWithPrivateField {
        private long hidden = 12345L;
    }

    /* --------------------------------------------------------------
     * Tests for createFieldAccessor(...)
     * -------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessor_PublicField_MethodHandleCreated() throws Exception {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        // The accessor should have a non‑null MethodHandle because the field is public.
        assertNotNull("MethodHandle should be created for public field", accessor.getMethodHandle());
        assertFalse("Accessor should represent a field, not a method", accessor.isMethod());
        assertTrue("Field is public", accessor.isPublic());

        SimpleClass instance = new SimpleClass();
        Object result = accessor.retrieve(instance);
        assertEquals("Value retrieved via accessor must match field value", 10, result);
    }

    @Test
    public void testCreateFieldAccessor_PrivateField_FallbackToReflection() throws Exception {
        Field field = SimpleClass.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateString");

        // Because the field is private, unreflectGetter will fail and the accessor will have a null MethodHandle.
        assertNull("MethodHandle should be null for private field", accessor.getMethodHandle());
        assertFalse("Accessor should represent a field, not a method", accessor.isMethod());
        assertFalse("Field is not public", accessor.isPublic());

        SimpleClass instance = new SimpleClass();
        Object result = accessor.retrieve(instance);
        assertEquals("Accessor should retrieve the private field via reflection", "secret", result);
    }

    @Test
    public void testCreateFieldAccessor_PrivateFieldInDifferentClass_FallbackPath() throws Exception {
        Field field = ClassWithPrivateField.class.getDeclaredField("hidden");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueHidden");

        // The lookup is not allowed to access a private field of another class, so MethodHandle creation fails.
        assertNull("MethodHandle should be null when IllegalAccessException occurs", accessor.getMethodHandle());
        assertFalse("Accessor should represent a field, not a method", accessor.isMethod());
        assertFalse("Field is not public", accessor.isPublic());

        ClassWithPrivateField instance = new ClassWithPrivateField();
        Object result = accessor.retrieve(instance);
        assertEquals("Fallback to Field.get() must succeed after setAccessible", 12345L, result);
    }

    /* --------------------------------------------------------------
     * Tests for createMethodAccessor(...)
     * -------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessor_SuccessfulCreation() throws Exception {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPublicInt", "uniqueMethod");

        assertNotNull("MethodHandle should be created for existing public method", accessor.getMethodHandle());
        assertTrue("Accessor should be flagged as a method accessor", accessor.isMethod());
        assertTrue("Method accessor is always public per implementation", accessor.isPublic());

        SimpleClass instance = new SimpleClass();
        Object result = accessor.retrieve(instance);
        assertEquals("Method invocation via accessor must return the same value as the field", 10, result);
    }

    @Test
    public void testCreateMethodAccessor_MethodNotFoundReturnsNull() throws Exception {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "uniqueMissing");

        assertNull("Accessor should be null when method cannot be found", accessor);
    }

    @Test
    public void testRetrieve_MethodHandleThrows_FallbackToField() throws Exception {
        // Use the 'badGetter' method which throws an exception; accessor should fall back to the field value.
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(field, "badGetter", "uniqueBad");

        assertNotNull("MethodHandle must be present even if the method throws", accessor.getMethodHandle());

        SimpleClass instance = new SimpleClass();
        Object result = accessor.retrieve(instance);
        // The fallback should read the actual field value (10) despite the method throwing.
        assertEquals("When MethodHandle invocation fails, retrieve should fallback to field access", 10, result);
    }

    @Test
    public void testRetrieve_NullTargetObject_ReturnsNull() throws Exception {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        // Passing null as the target object causes a NullPointerException inside field.get(),
        // which the accessor catches and converts to null.
        Object result = accessor.retrieve(null);
        assertNull("retrieve(null) must return null on any failure", result);
    }

    /* --------------------------------------------------------------
     * Tests for simple getters on Accessor
     * -------------------------------------------------------------- */

    @Test
    public void testAccessorMetadata_GettersReturnExpectedValues() throws Exception {
        Field field = SimpleClass.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateString");

        assertEquals("uniquePrivateString", accessor.getUniqueFieldName());
        assertEquals("privateString", accessor.getActualFieldName());
        assertEquals("privateString", accessor.getFieldOrMethodName());
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(SimpleClass.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getGenericType()); // generic type is the raw type for non‑generic fields
        assertFalse("isMethod should be false for a field accessor", accessor.isMethod());
        assertFalse("isPublic should reflect the field's visibility", accessor.isPublic());
    }

    @Test
    public void testMethodAccessorMetadata_GettersReturnExpectedValues() throws Exception {
        Field field = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPublicInt", "uniqueMethod");

        assertNotNull("Accessor must be created", accessor);
        assertEquals("uniqueMethod", accessor.getUniqueFieldName());
        assertEquals("getPublicInt", accessor.getFieldOrMethodName());
        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(SimpleClass.class, accessor.getDeclaringClass());
        assertEquals(int.class, accessor.getGenericType());
        assertTrue("isMethod should be true for a method accessor", accessor.isMethod());
        assertTrue("Method accessor is always marked public", accessor.isPublic());
    }
}
