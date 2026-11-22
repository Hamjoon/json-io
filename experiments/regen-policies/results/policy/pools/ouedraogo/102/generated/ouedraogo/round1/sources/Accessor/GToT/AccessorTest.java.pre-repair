package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;

/**
 * Tests for {@link Accessor}.
 */
public class AccessorTest {

    /* -------------------------------------------------------------
     * Helper class used throughout the tests.
     * ------------------------------------------------------------- */
    public static class Sample {
        public int publicInt = 42;
        private String privateString = "secret";

        public String getPrivateString() {
            return privateString;
        }

        // Method that deliberately throws – used to test fallback logic.
        public String getThrowing() {
            throw new RuntimeException("boom");
        }

        // Method with a mismatching return type (int instead of String)
        public int getIntMismatch() {
            return 99;
        }
    }

    /* -------------------------------------------------------------
     * 1. createFieldAccessor – public field
     * ------------------------------------------------------------- */
    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = Sample.class.getField("publicInt"); // public field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        assertNotNull(accessor);
        assertFalse(accessor.isMethod());
        assertTrue(accessor.isPublic());
        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals("uniquePublicInt", accessor.getUniqueFieldName());
        assertEquals("publicInt", accessor.getFieldOrMethodName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());
        assertEquals(field.getGenericType(), accessor.getGenericType());

        // retrieve should return the field value
        Sample s = new Sample();
        Object value = accessor.retrieve(s);
        assertEquals(42, value);
    }

    /* -------------------------------------------------------------
     * 2. createFieldAccessor – private field (needs setAccessible)
     * ------------------------------------------------------------- */
    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = Sample.class.getDeclaredField("privateString"); // private field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateString");

        assertNotNull(accessor);
        assertFalse(accessor.isMethod());
        assertFalse(accessor.isPublic()); // field itself is private
        assertEquals("privateString", accessor.getActualFieldName());

        Sample s = new Sample();
        Object value = accessor.retrieve(s);
        assertEquals("secret", value);
    }

    /* -------------------------------------------------------------
     * 3. createMethodAccessor – valid method
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMethodAccessorValid() throws Exception {
        // Use the private field just to give the accessor the correct type (String)
        Field field = Sample.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPrivateString", "uniqueGetter");

        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertTrue(accessor.isPublic()); // method is public
        assertEquals("getPrivateString", accessor.getFieldOrMethodName());

        Sample s = new Sample();
        Object value = accessor.retrieve(s);
        assertEquals("secret", value);

        // The underlying MethodHandle must be non‑null
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh);
    }

    /* -------------------------------------------------------------
     * 4. createMethodAccessor – method does not exist
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMethodAccessorMissingMethod() throws Exception {
        Field field = Sample.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "uid");

        assertNull(accessor);
    }

    /* -------------------------------------------------------------
     * 5. createMethodAccessor – mismatching return type
     * ------------------------------------------------------------- */
    @Test
    public void testCreateMethodAccessorMismatchingReturnType() throws Exception {
        // Field type is String, method returns int – should fail and return null
        Field field = Sample.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createMethodAccessor(field, "getIntMismatch", "uid");

        assertNull(accessor);
    }

    /* -------------------------------------------------------------
     * 6. retrieve – method handle throws, fallback to field.get()
     * ------------------------------------------------------------- */
    @Test
    public void testRetrieveMethodHandleThrowsFallsBackToField() throws Exception {
        // Accessor built for the method that throws, with the same field type (String)
        Field field = Sample.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createMethodAccessor(field, "getThrowing", "uid");

        assertNotNull(accessor);
        Sample s = new Sample();

        // The method will throw, so retrieve must fall back to the field value ("secret")
        Object value = accessor.retrieve(s);
        assertEquals("secret", value);
    }

    /* -------------------------------------------------------------
     * 7. retrieve – wrong target type (IllegalArgumentException) → null
     * ------------------------------------------------------------- */
    @Test
    public void testRetrieveWithWrongTargetReturnsNull() throws Exception {
        Field field = Sample.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uid");

        // Pass an object that is NOT an instance of Sample – should cause IllegalArgumentException
        Object result = accessor.retrieve(new Object());
        assertNull(result);
    }

    /* -------------------------------------------------------------
     * 8. getMethodHandle – field accessor fallback (null handle)
     * ------------------------------------------------------------- */
    @Test
    public void testGetMethodHandleForFallbackFieldAccessor() throws Exception {
        // Force the fallback path by using a field that cannot be unreflected (e.g., a synthetic field)
        // For simplicity, use a private field; the creation code still returns a MethodHandle,
        // but we can simulate the fallback by catching IllegalAccessException via reflection.
        // Instead we directly construct the Accessor via the private constructor using reflection.
        Field field = Sample.class.getDeclaredField("privateString");
        java.lang.reflect.Constructor<Accessor> ctor = Accessor.class
                .getDeclaredConstructor(Field.class, MethodHandle.class, String.class,
                        String.class, boolean.class, boolean.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(field, null, "uid", "privateString", false, false);

        assertNull(accessor.getMethodHandle());
    }

    /* -------------------------------------------------------------
     * 9. Miscellaneous accessor getters
     * ------------------------------------------------------------- */
    @Test
    public void testAccessorMetadataMethods() throws Exception {
        Field field = Sample.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uidPublicInt");

        // Verify metadata
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());
        assertEquals(int.class, ((Class<?>) accessor.getGenericType()));
        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals("uidPublicInt", accessor.getUniqueFieldName());
        assertEquals("publicInt", accessor.getFieldOrMethodName());
        assertTrue(accessor.isPublic());
        assertFalse(accessor.isMethod());
    }
}
