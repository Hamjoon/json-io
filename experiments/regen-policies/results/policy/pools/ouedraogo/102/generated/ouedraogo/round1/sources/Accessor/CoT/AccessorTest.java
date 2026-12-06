package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class AccessorTest {

    /* ----------------------------------------------------------------------
     * Helper classes used by the tests
     * ---------------------------------------------------------------------- */
    public static class SimpleClass {
        public int publicInt = 42;
        private String privateStr = "secret";

        public int getPublicInt() {
            return publicInt;
        }

        public String getPrivateStr() {
            return privateStr;
        }

        public int methodThrows() {
            throw new RuntimeException("boom");
        }
    }

    public static class GenericClass {
        public List<String> list = new ArrayList<>();
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (extracted from Accessor)
     * ---------------------------------------------------------------------- *
     *
     * public static Accessor createFieldAccessor(Field field, String uniqueFieldName)
     * public static Accessor createMethodAccessor(Field field, String methodName, String uniqueFieldName)
     * public Object retrieve(Object o)
     * public MethodHandle getMethodHandle()
     * public boolean isMethod()
     * public Class<?> getFieldType()
     * public Class<?> getDeclaringClass()
     * public Type getGenericType()
     * public String getActualFieldName()
     * public String getUniqueFieldName()
     * public String getFieldOrMethodName()
     * public boolean isPublic()
     *
     */

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessor_PublicField_RetrievesValue() throws Exception {
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(f, "uniquePublicInt");

        SimpleClass obj = new SimpleClass();
        Object value = accessor.retrieve(obj);
        assertEquals(42, value);
        assertTrue(accessor.isPublic());
        assertFalse(accessor.isMethod());
        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals("uniquePublicInt", accessor.getUniqueFieldName());
        assertEquals("publicInt", accessor.getFieldOrMethodName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(SimpleClass.class, accessor.getDeclaringClass());
        assertNotNull(accessor.getMethodHandle());
    }

    @Test
    public void testCreateFieldAccessor_PrivateField_RetrievesValue() throws Exception {
        Field f = SimpleClass.class.getDeclaredField("privateStr");
        Accessor accessor = Accessor.createFieldAccessor(f, "uniquePrivateStr");

        SimpleClass obj = new SimpleClass();
        Object value = accessor.retrieve(obj);
        assertEquals("secret", value);
        assertFalse(accessor.isPublic()); // field itself is private
        assertFalse(accessor.isMethod());
        assertEquals("privateStr", accessor.getActualFieldName());
        assertEquals("uniquePrivateStr", accessor.getUniqueFieldName());
        assertEquals("privateStr", accessor.getFieldOrMethodName());
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(SimpleClass.class, accessor.getDeclaringClass());
        // MethodHandle may be null if unreflectGetter failed; we only assert that retrieve works.
    }

    @Test
    public void testCreateMethodAccessor_ValidMethod_ReturnsMethodResult() throws Exception {
        Field f = SimpleClass.class.getField("publicInt"); // the field type matches return type of method
        Accessor accessor = Accessor.createMethodAccessor(f, "getPublicInt", "uniqueGetPublicInt");

        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertTrue(accessor.isPublic());
        assertEquals("getPublicInt", accessor.getFieldOrMethodName());

        SimpleClass obj = new SimpleClass();
        Object value = accessor.retrieve(obj);
        assertEquals(42, value);
        assertNotNull(accessor.getMethodHandle());
    }

    @Test
    public void testCreateMethodAccessor_NonExistingMethod_ReturnsNull() throws Exception {
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(f, "nonExistingMethod", "uniqueName");
        assertNull(accessor);
    }

    @Test
    public void testRetrieve_WithMethodHandleThrowing_FallsBackToField() throws Exception {
        // The method 'methodThrows' throws RuntimeException; accessor should fall back to field value.
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(f, "methodThrows", "uniqueMethodThrows");

        assertNotNull(accessor);
        SimpleClass obj = new SimpleClass();
        Object value = accessor.retrieve(obj);
        // fallback to field value (42) despite the method throwing.
        assertEquals(42, value);
    }

    @Test
    public void testRetrieve_NullTarget_ReturnsNull() throws Exception {
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(f, "uniquePublicInt");
        Object result = accessor.retrieve(null);
        assertNull(result);
    }

    @Test
    public void testGenericField_InformationReturnedCorrectly() throws Exception {
        Field f = GenericClass.class.getField("list");
        Accessor accessor = Accessor.createFieldAccessor(f, "uniqueList");

        assertEquals(List.class, accessor.getFieldType());
        assertEquals(GenericClass.class, accessor.getDeclaringClass());
        Type generic = accessor.getGenericType();
        assertEquals(f.getGenericType(), generic);
        assertEquals("list", accessor.getActualFieldName());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessor_FieldInNonPublicClass_FallsBackToFieldAccess() throws Exception {
        // Define a non‑public inner class with a package‑private field.
        class PackagePrivate {
            int pkgInt = 7;
        }
        Field f = PackagePrivate.class.getDeclaredField("pkgInt");
        // The field is not public, and the declaring class is not public.
        Accessor accessor = Accessor.createFieldAccessor(f, "uniquePkgInt");

        PackagePrivate obj = new PackagePrivate();
        Object value = accessor.retrieve(obj);
        assertEquals(7, value);
        // The accessor should still be usable even if the MethodHandle could not be created.
        // In this situation the MethodHandle is expected to be null.
        assertNull(accessor.getMethodHandle());
        assertFalse(accessor.isPublic());
    }

    @Test
    public void testCreateMethodAccessor_MethodNotPublic_ReturnsNull() throws Exception {
        // The method 'getPrivateStr' is public, but its return type (String) does not match the field type (String) – actually it matches.
        // To get a failure we use a method that is not public.
        class Hidden {
            private int hidden = 5;
            private int getHidden() { return hidden; }
        }
        Field f = Hidden.class.getDeclaredField("hidden");
        // Attempt to create a method accessor for a private method – should fail and return null.
        Accessor accessor = Accessor.createMethodAccessor(f, "getHidden", "uniqueHidden");
        assertNull(accessor);
    }

    @Test
    public void testIsMethodFlag_ForFieldAccessor_IsFalse() throws Exception {
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(f, "uniquePublicInt");
        assertFalse(accessor.isMethod());
    }

    @Test
    public void testIsMethodFlag_ForMethodAccessor_IsTrue() throws Exception {
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(f, "getPublicInt", "uniqueGetPublicInt");
        assertTrue(accessor.isMethod());
    }

    @Test
    public void testGetMethodHandle_NullWhenFallbackUsed() throws Exception {
        // Use a field in a non‑public inner class where unreflectGetter will throw IllegalAccessException.
        class Inner {
            private long secret = 123L;
        }
        Field f = Inner.class.getDeclaredField("secret");
        Accessor accessor = Accessor.createFieldAccessor(f, "uniqueSecret");
        // Because the field is private and the declaring class is not public, the MethodHandle creation fails.
        assertNull(accessor.getMethodHandle());
        // Retrieval should still work via reflection.
        Inner instance = new Inner();
        Object value = accessor.retrieve(instance);
        assertEquals(123L, value);
    }

    /* ----------------------------------------------------------------------
     * 4. Additional sanity checks for accessor metadata
     * ---------------------------------------------------------------------- */

    @Test
    public void testMetadataConsistency_FieldAccessor() throws Exception {
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(f, "myUniqueName");

        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals("myUniqueName", accessor.getUniqueFieldName());
        assertEquals("publicInt", accessor.getFieldOrMethodName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(SimpleClass.class, accessor.getDeclaringClass());
        assertEquals(Modifier.PUBLIC, f.getModifiers() & Modifier.PUBLIC);
        assertTrue(accessor.isPublic());
    }

    @Test
    public void testMetadataConsistency_MethodAccessor() throws Exception {
        Field f = SimpleClass.class.getField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(f, "getPublicInt", "methodUnique");

        assertEquals("publicInt", accessor.getActualFieldName()); // underlying field name
        assertEquals("methodUnique", accessor.getUniqueFieldName());
        assertEquals("getPublicInt", accessor.getFieldOrMethodName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(SimpleClass.class, accessor.getDeclaringClass());
        assertTrue(accessor.isPublic());
        assertTrue(accessor.isMethod());
    }
}
