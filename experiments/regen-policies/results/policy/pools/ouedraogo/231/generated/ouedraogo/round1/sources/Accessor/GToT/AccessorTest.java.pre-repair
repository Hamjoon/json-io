package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class AccessorTest {

    /* ----------------------------------------------------------------------
     * Helper classes used for the tests.
     * ---------------------------------------------------------------------- */

    /** Simple POJO with a public field and a public getter. */
    public static class SimplePojo {
        public int publicInt = 42;
        private String privateStr = "secret";

        public String getPrivateStr() {
            return privateStr;
        }
    }

    /** POJO where the getter deliberately throws an exception. */
    public static class ThrowingGetterPojo {
        private int value = 7;

        public int getValue() {
            throw new RuntimeException("boom");
        }
    }

    /** POJO with a non‑public method (package‑private). */
    static class PackagePrivateMethodPojo {
        private long id = 99L;

        long getId() {               // not public
            return id;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Tests for the static factory methods: createFieldAccessor & createMethodAccessor
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessor_publicField() throws NoSuchFieldException {
        Field field = SimplePojo.class.getField("publicInt"); // public field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        assertNotNull(accessor);
        assertFalse(accessor.isMethod());
        assertTrue(accessor.isPublic());
        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals("uniquePublicInt", accessor.getUniqueFieldName());
        assertEquals("publicInt", accessor.getFieldOrMethodName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(SimplePojo.class, accessor.getDeclaringClass());
        assertEquals(int.class, ((Class<?>) accessor.getGenericType()));
        assertNull(accessor.getMethodHandle()); // field accessor uses no method handle
    }

    @Test
    public void testCreateFieldAccessor_privateField() throws NoSuchFieldException {
        Field field = SimplePojo.class.getDeclaredField("privateStr"); // private field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateStr");

        assertNotNull(accessor);
        assertFalse(accessor.isMethod());
        // The field itself is not public, but the accessor still works (isPublic reflects field modifiers)
        assertFalse(accessor.isPublic());
        assertEquals("privateStr", accessor.getActualFieldName());
        assertEquals("uniquePrivateStr", accessor.getUniqueFieldName());
        assertEquals("privateStr", accessor.getFieldOrMethodName());
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(SimplePojo.class, accessor.getDeclaringClass());
    }

    @Test
    public void testCreateMethodAccessor_successful() throws NoSuchFieldException {
        // The method we will bind is SimplePojo.getPrivateStr()
        Field dummyField = SimplePojo.class.getDeclaredField("privateStr"); // type matches method return
        Accessor accessor = Accessor.createMethodAccessor(dummyField, "getPrivateStr", "uniqueGetter");

        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertTrue(accessor.isPublic()); // method is public
        assertEquals("getPrivateStr", accessor.getFieldOrMethodName());
        assertEquals("uniqueGetter", accessor.getUniqueFieldName());

        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh);
    }

    @Test
    public void testCreateMethodAccessor_nonExistingMethod_returnsNull() throws NoSuchFieldException {
        Field dummyField = SimplePojo.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(dummyField, "nonExistingMethod", "uid");
        assertNull(accessor);
    }

    @Test
    public void testCreateMethodAccessor_nonPublicMethod_returnsNull() throws NoSuchFieldException {
        Field dummyField = PackagePrivateMethodPojo.class.getDeclaredField("id");
        Accessor accessor = Accessor.createMethodAccessor(dummyField, "getId", "uid");
        assertNull(accessor); // publicLookup cannot find a non‑public method
    }

    /* ----------------------------------------------------------------------
     * 2. Tests for retrieve(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetrieve_fieldAccessor_returnsFieldValue() throws NoSuchFieldException {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uid");

        Object result = accessor.retrieve(pojo);
        assertEquals(42, result);
    }

    @Test
    public void testRetrieve_privateFieldAccessor_returnsFieldValue() throws NoSuchFieldException {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("privateStr");
        Accessor accessor = Accessor.createFieldAccessor(field, "uid");

        Object result = accessor.retrieve(pojo);
        assertEquals("secret", result);
    }

    @Test
    public void testRetrieve_methodAccessor_successful() throws NoSuchFieldException {
        SimplePojo pojo = new SimplePojo();
        Field dummy = SimplePojo.class.getDeclaredField("privateStr"); // method returns String
        Accessor accessor = Accessor.createMethodAccessor(dummy, "getPrivateStr", "uid");

        Object result = accessor.retrieve(pojo);
        assertEquals("secret", result);
    }

    @Test
    public void testRetrieve_methodAccessor_fallbackToFieldWhenMethodThrows() throws NoSuchFieldException {
        ThrowingGetterPojo pojo = new ThrowingGetterPojo();
        Field field = ThrowingGetterPojo.class.getDeclaredField("value");
        Accessor accessor = Accessor.createMethodAccessor(field, "getValue", "uid");

        // The method handle points to a method that throws; retrieve should fall back to field.get()
        Object result = accessor.retrieve(pojo);
        assertEquals(7, result);
    }

    @Test
    public void testRetrieve_nullTarget_returnsNull() throws NoSuchFieldException {
        Field field = SimplePojo.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uid");
        assertNull(accessor.retrieve(null));
    }

    @Test
    public void testRetrieve_fieldAccessThrows_returnsNull() throws NoSuchFieldException {
        // Use a static field (no instance needed) but pass an incompatible object to provoke IllegalArgumentException
        class Dummy {
            public int x = 10;
        }
        Field field = Dummy.class.getField("x");
        Accessor accessor = Accessor.createFieldAccessor(field, "uid");

        // Pass an object of a different class; field.get will throw IllegalArgumentException -> retrieve returns null
        Object result = accessor.retrieve(new SimplePojo());
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * 3. Tests for the simple getter methods of Accessor
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetterMethods_consistency() throws NoSuchFieldException {
        Field field = SimplePojo.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uid");

        assertEquals(field, getPrivateField(accessor, "field"));
        assertEquals(field.getType(), accessor.getFieldType());
        assertEquals(field.getDeclaringClass(), accessor.getDeclaringClass());
        assertEquals(field.getGenericType(), accessor.getGenericType());
        assertEquals(field.getName(), accessor.getActualFieldName());
        assertEquals("uid", accessor.getUniqueFieldName());
        assertEquals(field.getName(), accessor.getFieldOrMethodName());
        assertEquals(Modifier.isPublic(field.getModifiers()), accessor.isPublic());
        assertFalse(accessor.isMethod());
    }

    /* ----------------------------------------------------------------------
     * 4. Utility to access the private 'field' member for verification (reflection only for test purposes)
     * ---------------------------------------------------------------------- */
    private static Field getPrivateField(Accessor accessor, String name) {
        try {
            Field f = Accessor.class.getDeclaredField(name);
            f.setAccessible(true);
            return (Field) f.get(accessor);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
