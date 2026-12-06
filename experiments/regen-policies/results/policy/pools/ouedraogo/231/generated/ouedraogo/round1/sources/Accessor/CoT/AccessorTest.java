package com.cedarsoftware.io.reflect;

import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.lang.invoke.MethodHandle;

import static org.junit.Assert.*;

public class AccessorTest {

    /** Simple bean used for reflection based tests. */
    public static class Sample {
        public String publicField = "publicValue";
        private int privateField = 123;

        public static String staticField = "staticValue";

        public String getPublicField() {
            return publicField;
        }

        private int getPrivateField() {
            return privateField;
        }

        /** Method that deliberately throws an exception – used to test the fallback logic. */
        public String throwingMethod() {
            throw new RuntimeException("boom");
        }
    }

    /** Helper to obtain a {@link Field} object from {@link Sample}. */
    private static Field getField(String name) throws NoSuchFieldException {
        return Sample.class.getDeclaredField(name);
    }

    /* ----------------------------------------------------------------------
     *  Public method list (extracted from Accessor)
     * ----------------------------------------------------------------------
     *
     *  public static Accessor createFieldAccessor(Field field, String uniqueFieldName)
     *  public static Accessor createMethodAccessor(Field field, String methodName, String uniqueFieldName)
     *  public Object retrieve(Object o)
     *  public MethodHandle getMethodHandle()
     *  public boolean isMethod()
     *  public Class<?> getFieldType()
     *  public Class<?> getDeclaringClass()
     *  public Type getGenericType()
     *  public String getActualFieldName()
     *  public String getUniqueFieldName()
     *  public String getFieldOrMethodName()
     *  public boolean isPublic()
     *
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = getField("publicField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublic");

        assertNotNull(accessor);
        assertFalse(accessor.isMethod());
        assertTrue(accessor.isPublic());
        assertEquals("publicField", accessor.getActualFieldName());
        assertEquals("publicField", accessor.getFieldOrMethodName());
        assertEquals("uniquePublic", accessor.getUniqueFieldName());

        Sample instance = new Sample();
        assertEquals("publicValue", accessor.retrieve(instance));
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getGenericType());
        assertNull(accessor.getMethodHandle());
    }

    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = getField("privateField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivate");

        assertNotNull(accessor);
        assertFalse(accessor.isMethod());
        // private field → not public
        assertFalse(accessor.isPublic());
        assertEquals("privateField", accessor.getActualFieldName());

        Sample instance = new Sample();
        assertEquals(123, accessor.retrieve(instance));
    }

    @Test
    public void testCreateMethodAccessorSuccess() throws Exception {
        // Use the publicField's type (String) to locate the getter method "getPublicField"
        Field field = getField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPublicField", "uniqueMethod");

        assertNotNull(accessor);
        assertTrue(accessor.isMethod());
        assertTrue(accessor.isPublic());
        assertEquals("getPublicField", accessor.getFieldOrMethodName());
        assertEquals("publicField", accessor.getActualFieldName()); // underlying field name
        assertEquals("uniqueMethod", accessor.getUniqueFieldName());

        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh);

        Sample instance = new Sample();
        assertEquals("publicValue", accessor.retrieve(instance));
    }

    @Test
    public void testCreateMethodAccessorFailureReturnsNull() throws Exception {
        Field field = getField("publicField");
        // Non‑existent method name
        Accessor accessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "uniqueFail");
        assertNull(accessor);
    }

    @Test
    public void testRetrieveMethodHandleThrowsFallsBackToField() throws Exception {
        // Method "throwingMethod" throws RuntimeException; accessor should fall back to field value.
        Field field = getField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "throwingMethod", "uniqueFallback");

        assertNotNull(accessor);
        Sample instance = new Sample();
        // The field still holds "publicValue", so retrieve should return that value despite the method throwing.
        assertEquals("publicValue", accessor.retrieve(instance));
    }

    @Test
    public void testRetrieveWithIncompatibleTargetReturnsNull() throws Exception {
        Field field = getField("publicField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueIncompat");

        // Pass an object of a different type; field.get will throw IllegalArgumentException, which retrieve catches.
        String wrongTarget = "I am not a Sample";
        assertNull(accessor.retrieve(wrongTarget));
    }

    @Test
    public void testRetrieveStaticFieldWithNullTarget() throws Exception {
        Field staticFld = Sample.class.getDeclaredField("staticField");
        Accessor accessor = Accessor.createFieldAccessor(staticFld, "uniqueStatic");

        // static field can be accessed with a null target
        assertEquals("staticValue", accessor.retrieve(null));
    }

    /* ----------------------------------------------------------------------
     *  Additional getter tests (covering edge aspects)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetterMethodsReturnCorrectMetadata() throws Exception {
        Field field = getField("privateField");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueMeta");

        assertEquals(int.class, accessor.getFieldType());
        assertEquals(Sample.class, accessor.getDeclaringClass());

        Type generic = accessor.getGenericType();
        // For a plain int field, generic type is the same as the raw type.
        assertEquals(int.class, generic);
    }

    @Test
    public void testUniqueAndDisplayNames() throws Exception {
        Field field = getField("publicField");
        Accessor accessor = Accessor.createFieldAccessor(field, "com.example.Sample.publicField");

        assertEquals("com.example.Sample.publicField", accessor.getUniqueFieldName());
        assertEquals("publicField", accessor.getFieldOrMethodName());
    }

    @Test
    public void testIsPublicFlagForVariousVisibilities() throws Exception {
        // public field → true
        Field pub = getField("publicField");
        Accessor pubAcc = Accessor.createFieldAccessor(pub, "u1");
        assertTrue(pubAcc.isPublic());

        // private field → false
        Field prv = getField("privateField");
        Accessor prvAcc = Accessor.createFieldAccessor(prv, "u2");
        assertFalse(prvAcc.isPublic());

        // method accessor is always created with public = true (uses publicLookup)
        Accessor methAcc = Accessor.createMethodAccessor(pub, "getPublicField", "u3");
        assertNotNull(methAcc);
        assertTrue(methAcc.isPublic());
    }

    /* ----------------------------------------------------------------------
     *  Edge case: method accessor with a non‑public method (should fail and return null)
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessorNonPublicMethodReturnsNull() throws Exception {
        // "getPrivateField" is private; publicLookup cannot find it.
        Field field = getField("privateField");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPrivateField", "uniquePrivateMethod");
        assertNull(accessor);
    }
}
