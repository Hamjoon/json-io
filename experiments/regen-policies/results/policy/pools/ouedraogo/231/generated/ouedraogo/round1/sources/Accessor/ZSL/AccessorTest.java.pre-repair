package com.cedarsoftware.io.reflect;

import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.reflect.ParameterizedType;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorTest {

    /** Simple class with public and private fields and methods used by the tests. */
    public static class Sample {
        public int publicField = 42;
        private String privateField = "secret";

        public int getPublicField() {
            return publicField;
        }

        private String getPrivateField() {
            return privateField;
        }

        /** A method that deliberately throws an exception – used to test the fallback logic. */
        public int methodThrows() {
            throw new RuntimeException("boom");
        }
    }

    /** Class that contains a generic field – used to test getGenericType(). */
    public static class GenericSample {
        public List<String> list = java.util.Arrays.asList("a", "b");
    }

    /* --------------------------------------------------------------------- *
     *  Tests for createFieldAccessor()
     * --------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = Sample.class.getField("publicField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublic");

        // basic sanity checks
        assertNotNull(accessor);
        assertNotNull(accessor.getMethodHandle());               // should have a MethodHandle
        assertFalse(accessor.isMethod());                        // this is a field accessor
        assertTrue(accessor.isPublic());                         // field is public
        assertEquals("publicField", accessor.getActualFieldName());
        assertEquals("uniquePublic", accessor.getUniqueFieldName());
        assertEquals("publicField", accessor.getFieldOrMethodName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());
        assertEquals(field.getGenericType(), accessor.getGenericType());

        // retrieve the value from a Sample instance
        Sample sample = new Sample();
        sample.publicField = 77;
        assertEquals(77, accessor.retrieve(sample));
    }

    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = Sample.class.getDeclaredField("privateField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivate");

        assertNotNull(accessor);
        // The accessor may still have a MethodHandle (after setAccessible) – we accept either.
        assertNotNull(accessor.getMethodHandle());
        assertFalse(accessor.isMethod());
        assertFalse(accessor.isPublic());                         // field is private
        assertEquals("privateField", accessor.getActualFieldName());
        assertEquals("uniquePrivate", accessor.getUniqueFieldName());
        assertEquals("privateField", accessor.getFieldOrMethodName());
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());

        Sample sample = new Sample();
        assertEquals("secret", accessor.retrieve(sample));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for createMethodAccessor()
     * --------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessorSuccess() throws Exception {
        Field field = Sample.class.getField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPublicField", "uniqueMethod");

        assertNotNull(accessor);
        assertNotNull(accessor.getMethodHandle());
        assertTrue(accessor.isMethod());
        assertTrue(accessor.isPublic());
        assertEquals("getPublicField", accessor.getFieldOrMethodName());

        Sample sample = new Sample();
        sample.publicField = 123;
        assertEquals(123, accessor.retrieve(sample));
    }

    @Test
    public void testCreateMethodAccessorFailure() throws Exception {
        Field field = Sample.class.getField("publicField");
        // method name does not exist – should return null
        Accessor accessor = Accessor.createMethodAccessor(field, "nonExistingMethod", "uniqueFail");
        assertNull(accessor);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for retrieve() fallback behaviour
     * --------------------------------------------------------------------- */

    @Test
    public void testRetrieveMethodHandleThrowsAndFallsBackToField() throws Exception {
        // The method "methodThrows" always throws; retrieve() should fall back to field value.
        Field field = Sample.class.getField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "methodThrows", "uniqueFallback");

        assertNotNull(accessor);
        Sample sample = new Sample();
        sample.publicField = 555;
        // Even though the method throws, retrieve should return the field's value (555)
        assertEquals(555, accessor.retrieve(sample));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the simple getter methods
     * --------------------------------------------------------------------- */

    @Test
    public void testGetterMethodsOnGenericField() throws Exception {
        Field field = GenericSample.class.getField("list");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueGeneric");

        assertNotNull(accessor);
        assertEquals("list", accessor.getActualFieldName());
        assertEquals("uniqueGeneric", accessor.getUniqueFieldName());
        assertEquals("list", accessor.getFieldOrMethodName());
        assertEquals(List.class, accessor.getFieldType());
        assertEquals(GenericSample.class, accessor.getDeclaringClass());

        // Verify that the generic type is a ParameterizedType representing List<String>
        Type genericType = accessor.getGenericType();
        assertThat(genericType, instanceOf(ParameterizedType.class));
        ParameterizedType pt = (ParameterizedType) genericType;
        assertEquals(List.class, pt.getRawType());
        assertEquals(String.class, pt.getActualTypeArguments()[0]);
    }

    @Test
    public void testGetMethodHandleReturnsSameHandleUsedForRetrieval() throws Exception {
        Field field = Sample.class.getField("publicField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueHandle");

        assertNotNull(accessor);
        assertNotNull(accessor.getMethodHandle());

        // The handle should be usable directly – invoking it should give the same result as retrieve()
        Sample sample = new Sample();
        sample.publicField = 888;
        Object viaHandle = accessor.getMethodHandle().invoke(sample);
        Object viaRetrieve = accessor.retrieve(sample);
        assertEquals(viaHandle, viaRetrieve);
        assertEquals(888, viaRetrieve);
    }
}
