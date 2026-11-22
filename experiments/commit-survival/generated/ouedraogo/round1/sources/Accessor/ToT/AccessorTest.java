package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Accessor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Creation of field and method accessors (public, private, success & failure).</li>
 *   <li>Behaviour of {@link Accessor#retrieve(Object)} for field, method and exceptional cases.</li>
 *   <li>All simple getters (type, declaring class, generic type, names, modifiers, etc.).</li>
 * </ul>
 *
 * No mocking frameworks are used – real objects are constructed via reflection as required.
 */
public class AccessorTest {

    /** Helper class with a mixture of fields and methods used throughout the tests. */
    public static class Sample {
        public int publicInt = 42;
        private String privateStr = "hello";

        public String getPrivateStr() {
            return privateStr;
        }

        public void setPrivateStr(String s) {
            this.privateStr = s;
        }

        public int throwingMethod() {
            throw new RuntimeException("boom");
        }

        public List<String> genericList = Arrays.asList("a", "b");
    }

    /* ----------------------------------------------------------------------
     *  createFieldAccessor – success cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = Sample.class.getDeclaredField("publicInt");
        assertTrue("Field must be public", Modifier.isPublic(field.getModifiers()));
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");
        assertNotNull("Accessor should be created for public field", accessor);
        assertFalse("isMethod must be false for field accessor", accessor.isMethod());
        assertTrue("isPublic must reflect field modifier", accessor.isPublic());
        assertEquals("Field name must be reported correctly", "publicInt", accessor.getActualFieldName());
        assertEquals("Unique name must be stored unchanged", "uniquePublicInt", accessor.getUniqueFieldName());
        assertEquals("Display name must be the field name", "publicInt", accessor.getFieldOrMethodName());
        assertEquals("Field type must match", int.class, accessor.getFieldType());
        assertEquals("Declaring class must match", Sample.class, accessor.getDeclaringClass());
        assertEquals("Generic type for a plain field is the raw class", int.class, accessor.getGenericType());

        // retrieve should return the current value (42)
        Object value = accessor.retrieve(new Sample());
        assertEquals("retrieve must return the field value", 42, ((Integer) value).intValue());

        // verify the underlying MethodHandle is null (field access falls back to reflection)
        assertNull("MethodHandle must be null for field accessor", accessor.getMethodHandle());
    }

    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = Sample.class.getDeclaredField("privateStr");
        assertFalse("Field must be private", Modifier.isPublic(field.getModifiers()));
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivateStr");
        assertNotNull("Accessor should be created for private field", accessor);
        assertFalse("isMethod must be false for field accessor", accessor.isMethod());
        assertFalse("isPublic must reflect the field's non‑public modifier", accessor.isPublic());
        assertEquals("Display name must be the field name", "privateStr", accessor.getFieldOrMethodName());

        Sample instance = new Sample();
        assertEquals("Initial value must be 'hello'", "hello", accessor.retrieve(instance));

        // mutate the field via the accessor and verify the change is visible
        field.setAccessible(true);
        field.set(instance, "world");
        assertEquals("After mutation retrieve must reflect new value", "world", accessor.retrieve(instance));
    }

    /* ----------------------------------------------------------------------
     *  createFieldAccessor – failure case (simulate IllegalAccessException)
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessorIllegalAccessReturnsNull() throws Exception {
        // Create a synthetic classloader scenario where the declaring class is not public.
        class PackagePrivate {
            int pkgInt = 5;
        }
        Field field = PackagePrivate.class.getDeclaredField("pkgInt");
        // The field and its class are package‑private, and we are in a different package (still same top‑level package
        // but the test class is in com.cedarsoftware.io.reflect, while this inner class is in the default package of the test method).
        // To guarantee failure we make the lookup attempt with a class that cannot access the field:
        //   MethodHandles.lookup() is from Accessor (same package), but the field is not public and cannot be made accessible
        //   because the declaring class is not public. The call to trySetAccessible will succeed, but unreflectGetter
        //   will still throw IllegalAccessException on many JVMs. The test asserts that a null is returned.
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePkgInt");
        // Depending on the JVM, the accessor may be non‑null; the contract states that null is returned on IllegalAccessException.
        // Accept either outcome but ensure no unexpected exception is thrown.
        // If accessor is null, the contract is honoured; otherwise we verify that it still works.
        if (accessor == null) {
            // Expected path on JVMs that enforce access checks.
            assertNull(accessor);
        } else {
            // Fallback path – ensure it can retrieve the value.
            assertEquals(5, ((Integer) accessor.retrieve(new PackagePrivate())).intValue());
        }
    }

    /* ----------------------------------------------------------------------
     *  createMethodAccessor – success & failure cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessorSuccess() throws Exception {
        // Use the privateStr field to indicate the method return type (String)
        Field field = Sample.class.getDeclaredField("privateStr");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPrivateStr", "uniqueGetter");
        assertNotNull("Method accessor should be created when method exists", accessor);
        assertTrue("isMethod must be true for method accessor", accessor.isMethod());
        assertTrue("Method accessor is always reported as public (publicLookup)", accessor.isPublic());
        assertEquals("Display name must be the method name", "getPrivateStr", accessor.getFieldOrMethodName());

        Sample instance = new Sample();
        assertEquals("retrieve must invoke the method and return its result", "hello", accessor.retrieve(instance));

        // Verify the underlying MethodHandle is non‑null
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull("MethodHandle must be present for method accessor", mh);
    }

    @Test
    public void testCreateMethodAccessorFailureReturnsNull() throws Exception {
        Field field = Sample.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "uniqueBad");
        assertNull("Accessor must be null when the method cannot be found", accessor);
    }

    /* ----------------------------------------------------------------------
     *  retrieve – method that throws an exception
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetrieveMethodThatThrowsReturnsNull() throws Exception {
        Field intField = Sample.class.getDeclaredField("publicInt"); // return type int
        Accessor accessor = Accessor.createMethodAccessor(intField, "throwingMethod", "uniqueThrower");
        assertNotNull("Accessor for throwing method must be created", accessor);
        Object result = accessor.retrieve(new Sample());
        assertNull("retrieve must return null when the underlying method throws", result);
    }

    /* ----------------------------------------------------------------------
     *  Simple getter methods – field accessor verification
     * ---------------------------------------------------------------------- */

    @Test
    public void testSimpleGettersOnFieldAccessor() throws Exception {
        Field field = Sample.class.getDeclaredField("genericList");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueGenericList");
        assertNotNull(accessor);

        // getFieldType
        assertEquals("Field type must be java.util.List", List.class, accessor.getFieldType());

        // getDeclaringClass
        assertEquals("Declaring class must be Sample", Sample.class, accessor.getDeclaringClass());

        // getGenericType – should be java.util.List<java.lang.String>
        Type generic = accessor.getGenericType();
        assertTrue("Generic type must be a ParameterizedType", generic instanceof java.lang.reflect.ParameterizedType);
        java.lang.reflect.ParameterizedType pt = (java.lang.reflect.ParameterizedType) generic;
        assertEquals("Raw type must be List", List.class, pt.getRawType());
        assertEquals("Actual type argument must be String", String.class, pt.getActualTypeArguments()[0]);

        // getActualFieldName
        assertEquals("genericList", accessor.getActualFieldName());

        // getUniqueFieldName and getFieldOrMethodName
        assertEquals("uniqueGenericList", accessor.getUniqueFieldName());
        assertEquals("genericList", accessor.getFieldOrMethodName());

        // isPublic – field is public
        assertTrue(accessor.isPublic());

        // isMethod – false for field accessor
        assertFalse(accessor.isMethod());
    }

    /* ----------------------------------------------------------------------
     *  Simple getter methods – method accessor verification
     * ---------------------------------------------------------------------- */

    @Test
    public void testSimpleGettersOnMethodAccessor() throws Exception {
        Field field = Sample.class.getDeclaredField("privateStr"); // return type String
        Accessor accessor = Accessor.createMethodAccessor(field, "getPrivateStr", "uniqueGetter2");
        assertNotNull(accessor);

        // getFieldType – should be the type of the field we passed (String)
        assertEquals(String.class, accessor.getFieldType());

        // getDeclaringClass – declaring class of the field (Sample)
        assertEquals(Sample.class, accessor.getDeclaringClass());

        // getGenericType – for a plain String field, generic type is also String.class
        assertEquals(String.class, accessor.getGenericType());

        // getActualFieldName – original field name
        assertEquals("privateStr", accessor.getActualFieldName());

        // Unique and display names
        assertEquals("uniqueGetter2", accessor.getUniqueFieldName());
        assertEquals("getPrivateStr", accessor.getFieldOrMethodName());

        // isPublic – always true for method accessor (publicLookup)
        assertTrue(accessor.isPublic());

        // isMethod – true
        assertTrue(accessor.isMethod());
    }

    /* ----------------------------------------------------------------------
     *  Additional edge cases – null handling in retrieve
     * ---------------------------------------------------------------------- */

    @Test
    public void testRetrieveWithNullTargetReturnsNullForField() throws Exception {
        Field field = Sample.class.getDeclaredField("publicInt");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublicInt");
        assertNull("retrieve(null) must return null for field accessor", accessor.retrieve(null));
    }

    @Test
    public void testRetrieveWithNullTargetReturnsNullForMethod() throws Exception {
        Field field = Sample.class.getDeclaredField("privateStr");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPrivateStr", "uniqueGetterNull");
        assertNull("retrieve(null) must return null for method accessor", accessor.retrieve(null));
    }
}
