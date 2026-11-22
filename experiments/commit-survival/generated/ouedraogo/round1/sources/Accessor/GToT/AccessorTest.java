package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.Assert.*;

public class AccessorTest {

    /* ----------------------------------------------------------------------
     * Helper classes used by the tests
     * ---------------------------------------------------------------------- */

    /** Simple public class with a mix of public and private members. */
    public static class Sample {
        public int publicInt = 42;
        private String privateString = "hidden";

        public int getPublicInt() {
            return publicInt;
        }

        public String getPrivateString() {
            return privateString;
        }

        public int methodThrows() {
            throw new IllegalStateException("boom");
        }
    }

    /** Package‑private class (non‑public) used to verify the *isPublic* flag. */
    static class NonPublicClass {
        public long value = 123L;
    }

    /** Class that contains a generic field to test *getGenericType* handling. */
    public static class GenericSample {
        public List<String> stringList;
    }

    /* ----------------------------------------------------------------------
     * 1. Tests for createFieldAccessor – public field
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = Sample.class.getField("publicInt"); // public field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");

        assertNotNull("Accessor should be created for a public field", accessor);
        assertFalse("isMethod() must be false for field accessor", accessor.isMethod());
        assertTrue("isPublic() must be true for a public field", accessor.isPublic());

        // Verify basic metadata
        assertEquals("publicInt", accessor.getActualFieldName());
        assertEquals("publicInt", accessor.getFieldOrMethodName());
        assertEquals("uniquePublicInt", accessor.getUniqueFieldName());
        assertEquals(int.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());

        // Retrieve the value from a Sample instance
        Sample sample = new Sample();
        Object value = accessor.retrieve(sample);
        assertEquals(42, ((Integer) value).intValue());
    }

    /* ----------------------------------------------------------------------
     * 2. Tests for createFieldAccessor – private field (requires accessibility)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = Sample.class.getDeclaredField("privateString"); // private field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateString");

        assertNotNull("Accessor should be created for a private field", accessor);
        assertFalse(accessor.isMethod());
        assertFalse(accessor.isPublic()); // field itself is not public

        // Verify name handling
        assertEquals("privateString", accessor.getActualFieldName());
        assertEquals("privateString", accessor.getFieldOrMethodName());

        // Retrieve the value from a Sample instance
        Sample sample = new Sample();
        Object value = accessor.retrieve(sample);
        assertEquals("hidden", value);
    }

    /* ----------------------------------------------------------------------
     * 3. Edge case – retrieve on null target returns null (field accessor)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRetrieveFieldWithNullTarget() throws Exception {
        Field field = Sample.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");
        assertNull("retrieve(null) should return null when the target is null", accessor.retrieve(null));
    }

    /* ----------------------------------------------------------------------
     * 4. Tests for createMethodAccessor – successful method lookup
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateMethodAccessorValidMethod() throws Exception {
        Field dummy = Sample.class.getDeclaredField("publicInt"); // field needed only for the signature
        Accessor accessor = Accessor.createMethodAccessor(dummy, "getPublicInt", "uniqueGetPublicInt");

        assertNotNull("Accessor should be created for an existing method", accessor);
        assertTrue("isMethod() must be true for method accessor", accessor.isMethod());
        assertTrue("isPublic() must be true for a public method", accessor.isPublic());

        // Name handling
        assertEquals("getPublicInt", accessor.getFieldOrMethodName());

        // Retrieve using the method handle
        Sample sample = new Sample();
        Object value = accessor.retrieve(sample);
        assertEquals(42, ((Integer) value).intValue());
    }

    /* ----------------------------------------------------------------------
     * 5. Edge case – method that throws an exception should result in null
     * ---------------------------------------------------------------------- */
    @Test
    public void testRetrieveMethodThatThrowsException() throws Exception {
        Field dummy = Sample.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(dummy, "methodThrows", "uniqueMethodThrows");

        assertNotNull("Accessor should be created even if method throws at runtime", accessor);
        Sample sample = new Sample();
        Object result = accessor.retrieve(sample);
        assertNull("retrieve() must return null when the underlying method throws", result);
    }

    /* ----------------------------------------------------------------------
     * 6. Edge case – createMethodAccessor with a non‑existent method returns null
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateMethodAccessorInvalidMethod() throws Exception {
        Field dummy = Sample.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(dummy, "nonExistingMethod", "uniqueBad");
        assertNull("Accessor should be null when method name does not exist", accessor);
    }

    /* ----------------------------------------------------------------------
     * 7. Test isPublic flag for a field declared in a non‑public class
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsPublicForNonPublicDeclaringClass() throws Exception {
        Field field = NonPublicClass.class.getField("value");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueNonPublic");

        assertNotNull(accessor);
        // Declaring class is package‑private, therefore accessor.isPublic() must be false
        assertFalse("isPublic() must be false when declaring class is not public", accessor.isPublic());
    }

    /* ----------------------------------------------------------------------
     * 8. Test generic type handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testGenericFieldInfo() throws Exception {
        Field field = GenericSample.class.getField("stringList");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueGeneric");

        assertNotNull(accessor);
        assertEquals("java.util.List", accessor.getFieldType().getName());

        // The generic type should be java.util.List<java.lang.String>
        assertEquals("java.util.List<java.lang.String>", accessor.getGenericType().getTypeName());
    }

    /* ----------------------------------------------------------------------
     * 9. Verify getMethodHandle() returns non‑null for both field and method accessors
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetMethodHandleNonNull() throws Exception {
        // Field accessor
        Field f = Sample.class.getField("publicInt");
        Accessor fieldAcc = Accessor.createFieldAccessor(f, "unique");
        MethodHandle mhField = fieldAcc.getMethodHandle();
        assertNotNull("Field accessor should have a non‑null MethodHandle", mhField);

        // Method accessor
        Accessor methodAcc = Accessor.createMethodAccessor(f, "getPublicInt", "unique");
        MethodHandle mhMethod = methodAcc.getMethodHandle();
        assertNotNull("Method accessor should have a non‑null MethodHandle", mhMethod);
    }

    /* ----------------------------------------------------------------------
     * 10. Verify that retrieve works for primitive fields (boxing)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRetrievePrimitiveFieldBoxing() throws Exception {
        Field field = Sample.class.getField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrim");
        Sample sample = new Sample();
        Object result = accessor.retrieve(sample);
        assertTrue("Result should be an instance of Integer", result instanceof Integer);
        assertEquals(42, ((Integer) result).intValue());
    }
}
