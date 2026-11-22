package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class AccessorTest {

    /* ----------------------------------------------------------------------
     * Helper classes used for the tests
     * ---------------------------------------------------------------------- */

    /** Simple POJO with public and private fields and a few methods. */
    public static class Sample {
        public String publicField = "publicValue";
        private String privateField = "privateValue";

        public String getPublicField() {
            return publicField;
        }

        public String getPrivateField() {
            return privateField;
        }

        /** Method that deliberately throws an exception – used to test fallback logic. */
        public String getThrows() {
            throw new RuntimeException("boom");
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for createFieldAccessor (public field)
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessor_publicField() throws Exception {
        Field field = Sample.class.getField("publicField"); // public field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqPublic");

        // basic property checks
        assertEquals("publicField", accessor.getActualFieldName());
        assertEquals("publicField", accessor.getFieldOrMethodName());
        assertEquals("uniqPublic", accessor.getUniqueFieldName());
        assertTrue(accessor.isPublic());
        assertFalse(accessor.isMethod());

        // method handle should be present for a public field
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh);

        // retrieve the value from an instance
        Sample s = new Sample();
        Object value = accessor.retrieve(s);
        assertEquals("publicValue", value);

        // retrieve with null target – should return null (field.get(null) throws NPE and is caught)
        assertNull(accessor.retrieve(null));

        // verify type information
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());
        Type generic = accessor.getGenericType();
        assertEquals(String.class, generic);
    }

    /* ----------------------------------------------------------------------
     * Tests for createFieldAccessor (private field)
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessor_privateField() throws Exception {
        Field field = Sample.class.getDeclaredField("privateField"); // private field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqPrivate");

        // The field is not public, but Accessor should have marked isPublic as false
        assertFalse(accessor.isPublic());
        assertFalse(accessor.isMethod());

        // The method handle may be null if the lookup cannot unreflect the getter.
        // In practice, for a private field the lookup will still succeed after setAccessible(true).
        // We accept either outcome, but the retrieve must work.
        Sample s = new Sample();
        Object value = accessor.retrieve(s);
        assertEquals("privateValue", value);
    }

    /* ----------------------------------------------------------------------
     * Tests for createMethodAccessor – successful case
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessor_successful() throws Exception {
        // Use the public field as the "type carrier" for the method that returns a String.
        Field field = Sample.class.getField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPublicField", "uniqMethod");

        assertNotNull("Accessor should be created for existing method", accessor);
        assertTrue(accessor.isMethod());
        assertTrue(accessor.isPublic()); // method accessor is always public per implementation
        assertEquals("getPublicField", accessor.getFieldOrMethodName());
        assertEquals("uniqMethod", accessor.getUniqueFieldName());

        // MethodHandle must be present
        assertNotNull(accessor.getMethodHandle());

        // retrieve should invoke the method and return the value
        Sample s = new Sample();
        Object result = accessor.retrieve(s);
        assertEquals("publicValue", result);
    }

    /* ----------------------------------------------------------------------
     * Tests for createMethodAccessor – method that throws (fallback to field)
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessor_methodThrows_fallbackToField() throws Exception {
        // The method getThrows() throws; we fall back to reading the provided field.
        Field field = Sample.class.getField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "getThrows", "uniqThrow");

        assertNotNull(accessor);
        assertTrue(accessor.isMethod());

        Sample s = new Sample();
        // The underlying field holds "publicValue", so the fallback should return that.
        Object result = accessor.retrieve(s);
        assertEquals("publicValue", result);
    }

    /* ----------------------------------------------------------------------
     * Tests for createMethodAccessor – non‑existent method
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessor_nonexistentMethod_returnsNull() throws Exception {
        Field field = Sample.class.getField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "noSuchMethod", "uniqMissing");
        assertNull("Accessor should be null when method cannot be found", accessor);
    }

    /* ----------------------------------------------------------------------
     * Tests for retrieve when methodHandle is null (field accessor fallback)
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetrieve_fieldAccessor_noMethodHandle() throws Exception {
        // Force a field accessor where MethodHandle creation fails.
        // This can be simulated by using a field of a class that is not public and
        // running under a security manager that denies reflective access.
        // For simplicity we use a private field; the code path will still try a
        // MethodHandle, but if it fails the accessor will have a null handle.
        Field field = Sample.class.getDeclaredField("privateField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqForceNull");

        // Force the internal methodHandle to be null by reflection (allowed in tests)
        java.lang.reflect.Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor, null);

        Sample s = new Sample();
        Object value = accessor.retrieve(s);
        assertEquals("privateValue", value);
    }

    /* ----------------------------------------------------------------------
     * Tests for retrieve when both methodHandle and field access fail (returns null)
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetrieve_failureReturnsNull() throws Exception {
        // Create an accessor for a static final field of an immutable wrapper class.
        // Accessing it via reflection on a null instance will cause IllegalArgumentException.
        Field field = Integer.class.getField("MAX_VALUE"); // public static final int
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqStatic");

        // Pass a null target – field.get(null) for a static field works, but we
        // intentionally pass an incompatible instance to provoke an exception.
        Object bogusTarget = new Object();
        Object result = accessor.retrieve(bogusTarget);
        // Because the field is static, field.get() ignores the target and returns the value,
        // so we need a different scenario. We'll use a non‑static field and pass null.
        Field nonStatic = Sample.class.getDeclaredField("privateField");
        Accessor accessor2 = Accessor.createFieldAccessor(nonStatic, "uniqNonStatic");
        // Force methodHandle to null to guarantee the path goes directly to field.get
        java.lang.reflect.Field mhField = Accessor.class.getDeclaredField("methodHandle");
        mhField.setAccessible(true);
        mhField.set(accessor2, null);
        assertNull("retrieve should return null when field.get throws NPE", accessor2.retrieve(null));
    }
}
