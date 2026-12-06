package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class AccessorTest {

    /* -----------------------------------------------------------------------
     * Helper classes used for reflection in the tests
     * ----------------------------------------------------------------------- */

    /** Simple public class with both public and private members */
    public static class PublicClass {
        public String pubField = "pubValue";
        private int privField = 42;

        public String getPubField() {
            return pubField;
        }

        private int getPrivField() {
            return privField;
        }

        public String explode() {
            throw new IllegalStateException("boom");
        }
    }

    /** Package‑private class (no explicit modifier) */
    static class PackagePrivateClass {
        public long id = 123L;
    }

    /** Class containing a generic field */
    public static class GenericClass<T> {
        public List<T> list;
    }

    /** Class used to test a method that throws an exception */
    public static class BadMethodClass {
        public String dummy = "dummy";

        public String badMethod() {
            throw new RuntimeException("expected");
        }
    }

    /* -----------------------------------------------------------------------
     * Tests for field based accessors
     * ----------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = PublicClass.class.getField("pubField"); // public field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePub");

        assertNotNull("Accessor should be created for a public field", accessor);
        assertFalse("Accessor should represent a field, not a method", accessor.isMethod());
        assertTrue("Public field should be reported as public", accessor.isPublic());

        // basic metadata checks
        assertEquals("pubField", accessor.getActualFieldName());
        assertEquals("uniquePub", accessor.getUniqueFieldName());
        assertEquals("pubField", accessor.getFieldOrMethodName());
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(PublicClass.class, accessor.getDeclaringClass());
        assertEquals(field.getGenericType(), accessor.getGenericType());

        // retrieve value from an instance
        PublicClass instance = new PublicClass();
        assertEquals("pubValue", accessor.retrieve(instance));

        // MethodHandle should be non‑null for field accessor
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull("MethodHandle for field accessor must be non‑null", mh);
    }

    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = PublicClass.class.getDeclaredField("privField"); // private field
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePriv");

        assertNotNull("Accessor should be created even for a private field", accessor);
        assertFalse("Accessor should represent a field, not a method", accessor.isMethod());
        assertFalse("Private field should be reported as not public", accessor.isPublic());

        // retrieve the private value
        PublicClass instance = new PublicClass();
        Object retrieved = accessor.retrieve(instance);
        assertTrue("Retrieved value should be an Integer", retrieved instanceof Integer);
        assertEquals(42, ((Integer) retrieved).intValue());
    }

    @Test
    public void testRetrieveWithNullTargetReturnsNull() throws Exception {
        Field field = PublicClass.class.getField("pubField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueNullTarget");

        // Passing null as the target object should result in null (caught exception)
        assertNull("retrieve(null) must return null when the underlying field is instance‑based", accessor.retrieve(null));
    }

    @Test
    public void testCreateFieldAccessorOnPackagePrivateClass() throws Exception {
        Field field = PackagePrivateClass.class.getField("id");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueId");

        assertNotNull(accessor);
        // The declaring class is package‑private, therefore the accessor should not be considered public
        assertFalse("Accessor should report false for isPublic when the declaring class is not public", accessor.isPublic());

        PackagePrivateClass instance = new PackagePrivateClass();
        assertEquals(123L, accessor.retrieve(instance));
    }

    @Test
    public void testGenericFieldAccessor() throws Exception {
        Field field = GenericClass.class.getDeclaredField("list");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueGeneric");

        assertNotNull(accessor);
        Type generic = accessor.getGenericType();
        assertNotNull("Generic type should not be null", generic);
        assertTrue("Generic type name should contain java.util.List",
                generic.getTypeName().contains("java.util.List"));
    }

    /* -----------------------------------------------------------------------
     * Tests for method based accessors
     * ----------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessorPublicMethod() throws Exception {
        // Use any field of the correct return type – here we reuse the public field 'pubField' (type String)
        Field dummy = PublicClass.class.getField("pubField");
        Accessor accessor = Accessor.createMethodAccessor(dummy, "getPubField", "uniqueGetter");

        assertNotNull("Method accessor should be created for a public method", accessor);
        assertTrue("Accessor should indicate it represents a method", accessor.isMethod());
        assertTrue("Public method accessor must be reported as public", accessor.isPublic());
        assertEquals("getPubField", accessor.getFieldOrMethodName());

        // retrieve via method handle
        PublicClass instance = new PublicClass();
        assertEquals("pubValue", accessor.retrieve(instance));

        // MethodHandle must be present
        assertNotNull(accessor.getMethodHandle());
    }

    @Test
    public void testCreateMethodAccessorPrivateMethodReturnsNull() throws Exception {
        // The method 'getPrivField' is private – publicLookup() should fail and the factory must return null
        Field dummy = PublicClass.class.getDeclaredField("privField");
        Accessor accessor = Accessor.createMethodAccessor(dummy, "getPrivField", "uniquePrivateMethod");

        assertNull("Factory must return null when trying to create an accessor for a non‑public method", accessor);
    }

    @Test
    public void testMethodAccessorWhenMethodThrowsExceptionReturnsNull() throws Exception {
        // The method 'explode' throws an exception each time it is invoked
        Field dummy = PublicClass.class.getField("pubField"); // return type String matches explode()
        Accessor accessor = Accessor.createMethodAccessor(dummy, "explode", "uniqueExplode");

        assertNotNull(accessor);
        PublicClass instance = new PublicClass();
        assertNull("retrieve should return null when the underlying method throws", accessor.retrieve(instance));
    }

    @Test
    public void testMethodAccessorWithExceptionThrowingMethodOnDifferentClass() throws Exception {
        // Use BadMethodClass.badMethod() which throws RuntimeException
        Field dummy = BadMethodClass.class.getField("dummy"); // String type matches badMethod()
        Accessor accessor = Accessor.createMethodAccessor(dummy, "badMethod", "uniqueBadMethod");

        assertNotNull(accessor);
        BadMethodClass instance = new BadMethodClass();
        assertNull("retrieve must return null when the invoked method throws an exception", accessor.retrieve(instance));
    }

    /* -----------------------------------------------------------------------
     * Additional sanity checks for the Accessor API
     * ----------------------------------------------------------------------- */

    @Test
    public void testAccessorMetadataConsistency() throws Exception {
        Field field = PublicClass.class.getField("pubField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueMeta");

        assertEquals(field.getName(), accessor.getActualFieldName());
        assertEquals("uniqueMeta", accessor.getUniqueFieldName());
        assertEquals(field.getName(), accessor.getFieldOrMethodName());
        assertEquals(field.getModifiers(), Modifier.isPublic(field.getModifiers()) ? Modifier.PUBLIC : field.getModifiers());
        assertEquals(field.getType(), accessor.getFieldType());
        assertEquals(field.getDeclaringClass(), accessor.getDeclaringClass());
        assertEquals(field.getGenericType(), accessor.getGenericType());
    }

    @Test
    public void testAccessorGetMethodHandleReturnsNullOnlyWhenFactoryFailed() throws Exception {
        // Create a method accessor that fails (private method) – factory returns null
        Field dummy = PublicClass.class.getDeclaredField("privField");
        Accessor failedAccessor = Accessor.createMethodAccessor(dummy, "getPrivField", "failed");

        assertNull("Factory returned null, so accessor is null", failedAccessor);

        // For a successful field accessor the handle must be non‑null
        Field field = PublicClass.class.getField("pubField");
        Accessor goodAccessor = Accessor.createFieldAccessor(field, "good");
        assertNotNull("MethodHandle should be present for a successful accessor", goodAccessor.getMethodHandle());
    }
}
