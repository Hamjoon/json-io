package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorTest {

    /** Simple POJO with various field visibilities and a method that throws. */
    public static class Sample {
        public int publicInt = 42;
        private String privateString = "secret";
        public int value = 99;

        public int getValueThrow() {
            throw new RuntimeException("Intentional exception from method");
        }

        public String getPrivateString() {
            return privateString;
        }
    }

    /**
     * Verify that a public field creates a proper accessor:
     * - isMethod = false
     * - isPublic = true
     * - field type, name and value are correct
     */
    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = Sample.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        assertNotNull("Accessor should not be null", accessor);
        assertFalse("Accessor should represent a field, not a method", accessor.isMethod());
        assertTrue("Public field should be marked as public", accessor.isPublic());
        assertEquals("Unique field name should be preserved", "uniquePublicInt", accessor.getUniqueFieldName());
        assertEquals("Actual field name should match", "publicInt", accessor.getActualFieldName());
        assertEquals("Field or method name should be field name", "publicInt", accessor.getFieldOrMethodName());
        assertEquals("Field type should be int", int.class, accessor.getFieldType());

        Sample instance = new Sample();
        Object retrieved = accessor.retrieve(instance);
        assertThat("Retrieved value should match field value", retrieved, is((Object) 42));
    }

    /**
     * Verify that a private field is still accessible via the accessor
     * (the accessor should set the field accessible internally).
     */
    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = Sample.class.getDeclaredField("privateString");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateString");

        assertNotNull(accessor);
        assertFalse(accessor.isMethod());
        assertFalse("Private field should not be marked as public", accessor.isPublic());
        assertEquals("privateString", accessor.getActualFieldName());

        Sample instance = new Sample();
        Object retrieved = accessor.retrieve(instance);
        assertThat("Private field value should be retrieved", retrieved, is((Object) "secret"));
    }

    /**
     * A method accessor is created for a public method.  The accessor should report
     * isMethod=true and expose the underlying MethodHandle.
     */
    @Test
    public void testCreateMethodAccessorProperties() throws Exception {
        Field field = Sample.class.getDeclaredField("value");
        Accessor accessor = Accessor.createMethodAccessor(field, "getValueThrow", "uniqueValueMethod");

        assertNotNull("Method accessor should be created", accessor);
        assertTrue("Accessor should be flagged as a method", accessor.isMethod());
        assertTrue("Method accessor should be public", accessor.isPublic());
        assertEquals("Method name should be stored", "getValueThrow", accessor.getFieldOrMethodName());
        assertEquals("Unique name should be preserved", "uniqueValueMethod", accessor.getUniqueFieldName());
        assertNotNull("MethodHandle should be present", accessor.getMethodHandle());
        assertEquals(int.class, accessor.getFieldType());
    }

    /**
     * When the method invoked via a MethodHandle throws an exception, the accessor
     * should fall back to reading the underlying field directly.
     */
    @Test
    public void testRetrieveWithMethodHandleExceptionFallsBackToField() throws Exception {
        Field field = Sample.class.getDeclaredField("value");
        Accessor accessor = Accessor.createMethodAccessor(field, "getValueThrow", "uniqueValueMethod");

        Sample instance = new Sample();
        // The method throws; retrieve should catch and then return the field's value (99)
        Object result = accessor.retrieve(instance);
        assertThat("Fallback to field value after method exception", result, is((Object) 99));
    }

    /**
     * If the target object is null, field access will throw NPE and the accessor should return null.
     */
    @Test
    public void testRetrieveReturnsNullWhenTargetIsNull() throws Exception {
        Field field = Sample.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        Object result = accessor.retrieve(null);
        assertNull("Retrieving from a null target should yield null", result);
    }

    /**
     * Verify generic type exposure for a field with a generic declaration.
     */
    @Test
    public void testGenericTypeExposure() throws Exception {
        class GenericHolder {
            public java.util.List<String> list = java.util.Collections.emptyList();
        }

        Field field = GenericHolder.class.getField("list");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueList");

        assertEquals("Generic type should be captured from the field",
                java.util.List.class, ((java.lang.reflect.ParameterizedType) accessor.getGenericType()).getRawType());
    }

    /**
     * Ensure that the declaring class reported by the accessor matches the field's declaring class.
     */
    @Test
    public void testDeclaringClass() throws Exception {
        Field field = Sample.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        assertEquals("Declaring class should be Sample", Sample.class, accessor.getDeclaringClass());
    }
}
