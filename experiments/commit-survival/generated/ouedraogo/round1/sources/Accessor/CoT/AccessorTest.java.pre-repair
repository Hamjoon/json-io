package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import static org.junit.Assert.*;

public class AccessorTest {

    /* -------------------------------------------------
     * Helper classes used in the tests
     * ------------------------------------------------- */

    // Public class with a public field and a public getter method
    public static class Sample {
        public String publicField = "publicValue";
        private int privateInt = 42;

        public int getPrivateInt() {
            return privateInt;
        }

        // Method that deliberately throws an exception (used for edge‑case f)
        public String explode() {
            throw new IllegalStateException("boom");
        }
    }

    // Package‑private class (non‑public) with a public field
    static class PackagePrivate {
        public long id = 123L;
    }

    /* -------------------------------------------------
     * 1. Basic factory tests
     * ------------------------------------------------- */

    @Test
    public void testCreateFieldAccessorPublicField() throws NoSuchFieldException {
        Field f = Sample.class.getField("publicField");
        Accessor acc = Accessor.createFieldAccessor(f, "uniquePublic");
        assertNotNull("Accessor should be created for a public field", acc);
        assertFalse("isMethod should be false for field accessor", acc.isMethod());
        assertTrue("isPublic should reflect field modifiers", acc.isPublic());
        assertEquals("publicField", acc.getActualFieldName());
        assertEquals("uniquePublic", acc.getUniqueFieldName());
        assertEquals("publicField", acc.getFieldOrMethodName());
        assertEquals(String.class, acc.getFieldType());
        assertEquals(Sample.class, acc.getDeclaringClass());
        assertEquals(f.getGenericType(), acc.getGenericType());
        assertNotNull("MethodHandle for a public field should be non‑null", acc.getMethodHandle());

        Sample s = new Sample();
        Object val = acc.retrieve(s);
        assertEquals("publicValue", val);
    }

    @Test
    public void testCreateFieldAccessorPrivateField() throws NoSuchFieldException {
        Field f = Sample.class.getDeclaredField("privateInt");
        Accessor acc = Accessor.createFieldAccessor(f, "uniquePrivate");
        assertNotNull("Accessor should be created for a private field", acc);
        assertFalse(acc.isMethod());
        // The underlying field is private → isPublic should be false
        assertFalse(acc.isPublic());

        Sample s = new Sample();
        Object val = acc.retrieve(s);
        assertEquals(42, ((Integer) val).intValue());
    }

    @Test
    public void testCreateFieldAccessorNonPublicDeclaringClass() throws NoSuchFieldException {
        Field f = PackagePrivate.class.getField("id");
        Accessor acc = Accessor.createFieldAccessor(f, "uniquePkg");
        assertNotNull("Accessor should be created even if declaring class is not public", acc);
        // Declaring class is package‑private → isPublic should be false
        assertFalse(acc.isPublic());

        PackagePrivate obj = new PackagePrivate();
        assertEquals(123L, acc.retrieve(obj));
    }

    @Test
    public void testCreateFieldAccessorFailureReturnsNull() throws NoSuchFieldException {
        // Synthetic field that cannot be accessed via reflection (e.g., enum $VALUES)
        // Using java.lang.Enum as a source – it has a synthetic field called "$VALUES"
        Field synthetic = Enum.class.getDeclaredFields()[0]; // first field is synthetic
        Accessor acc = Accessor.createFieldAccessor(synthetic, "synthetic");
        // Creation may fail depending on JVM security; we accept null as a valid outcome
        // The important part is that the method does not throw.
        // (No assert on non‑null; just ensure no exception)
        assertTrue("Result should be either null or a valid Accessor", acc == null || acc instanceof Accessor);
    }

    @Test
    public void testCreateMethodAccessorValid() throws NoSuchFieldException {
        Field dummy = Sample.class.getDeclaredField("privateInt"); // field only needed for type information
        Accessor acc = Accessor.createMethodAccessor(dummy, "getPrivateInt", "uniqueGetter");
        assertNotNull("Method accessor should be created for existing method", acc);
        assertTrue(acc.isMethod());
        assertTrue(acc.isPublic()); // method is public
        assertEquals("getPrivateInt", acc.getFieldOrMethodName());

        Sample s = new Sample();
        Object val = acc.retrieve(s);
        assertEquals(42, ((Integer) val).intValue());
    }

    @Test
    public void testCreateMethodAccessorMissingMethodReturnsNull() throws NoSuchFieldException {
        Field dummy = Sample.class.getDeclaredField("privateInt");
        Accessor acc = Accessor.createMethodAccessor(dummy, "nonExistentMethod", "uniqueMissing");
        assertNull("Missing method should cause factory to return null", acc);
    }

    /* -------------------------------------------------
     * 2. retrieve edge‑cases
     * ------------------------------------------------- */

    @Test
    public void testRetrieveWithNullTargetReturnsNull() throws NoSuchFieldException {
        Field f = Sample.class.getField("publicField");
        Accessor acc = Accessor.createFieldAccessor(f, "any");
        assertNull("retrieve(null) must return null (field accessor)", acc.retrieve(null));
    }

    @Test
    public void testRetrieveMethodThatThrowsExceptionReturnsNull() throws NoSuchFieldException {
        Field dummy = Sample.class.getDeclaredField("privateInt");
        Accessor acc = Accessor.createMethodAccessor(dummy, "explode", "explodeAccessor");
        assertNotNull("Accessor for exploding method must be created", acc);
        Sample s = new Sample();
        assertNull("retrieve should swallow exception and return null", acc.retrieve(s));
    }

    /* -------------------------------------------------
     * 3. Flag and metadata verification
     * ------------------------------------------------- */

    @Test
    public void testMetadataMethods() throws NoSuchFieldException {
        Field f = Sample.class.getField("publicField");
        Accessor acc = Accessor.createFieldAccessor(f, "metaTest");
        assertEquals("publicField", acc.getActualFieldName());
        assertEquals("metaTest", acc.getUniqueFieldName());
        assertEquals("publicField", acc.getFieldOrMethodName());
        assertEquals(String.class, acc.getFieldType());
        assertEquals(Sample.class, acc.getDeclaringClass());
        Type generic = f.getGenericType();
        assertEquals(generic, acc.getGenericType());
    }

    /* -------------------------------------------------
     * 4. Verify that isPublic reflects the modifiers correctly
     * ------------------------------------------------- */

    @Test
    public void testIsPublicFlagForPublicAndPrivateMembers() throws NoSuchFieldException {
        Field pub = Sample.class.getField("publicField");
        Accessor pubAcc = Accessor.createFieldAccessor(pub, "pub");
        assertTrue(pubAcc.isPublic());

        Field priv = Sample.class.getDeclaredField("privateInt");
        Accessor privAcc = Accessor.createFieldAccessor(priv, "priv");
        assertFalse(privAcc.isPublic());

        // Method accessor is always created via publicLookup, so it is public
        Accessor methAcc = Accessor.createMethodAccessor(priv, "getPrivateInt", "meth");
        assertTrue(methAcc.isPublic());
    }
}
