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

    /* --------------------------------------------------------------------- *
     * Helper classes used in the tests
     * --------------------------------------------------------------------- */

    public static class PublicSample {
        public String name = "publicName";

        public String getName() {
            return name;
        }
    }

    public static class PrivateSample {
        private int id = 42;

        public int getId() {
            return id;
        }
    }

    public static class GenericSample {
        public List<String> strings;
    }

    /* --------------------------------------------------------------------- *
     * Tests for field accessor creation and behaviour
     * --------------------------------------------------------------------- */

    @Test
    public void testCreatePublicFieldAccessor() throws Exception {
        Field field = PublicSample.class.getDeclaredField("name");
        assertTrue(Modifier.isPublic(field.getModifiers()));
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueName");
        assertNotNull("Accessor should be created for public field", accessor);

        // basic properties
        assertFalse("isMethod should be false for field accessor", accessor.isMethod());
        assertEquals("fieldOrMethodName should be the field name", "name", accessor.getFieldOrMethodName());
        assertEquals("unique field name should be preserved", "uniqueName", accessor.getUniqueFieldName());
        assertEquals("actual field name should match", "name", accessor.getActualFieldName());
        assertTrue("isPublic should reflect field modifiers", accessor.isPublic());

        // type information
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(PublicSample.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getGenericType());

        // retrieve value
        PublicSample instance = new PublicSample();
        Object value = accessor.retrieve(instance);
        assertEquals("publicName", value);
    }

    @Test
    public void testCreatePrivateFieldAccessor() throws Exception {
        Field field = PrivateSample.class.getDeclaredField("id");
        assertFalse(Modifier.isPublic(field.getModifiers()));

        // The factory should attempt to make the field accessible via MetaUtils.trySetAccessible
        Accessor accessor = Accessor.createFieldAccessor(field, "privateId");
        assertNotNull("Accessor should be created for private field", accessor);
        assertFalse("isPublic flag should be false for private field", accessor.isPublic());

        PrivateSample instance = new PrivateSample();
        Object retrieved = accessor.retrieve(instance);
        assertEquals(42, retrieved);
    }

    @Test
    public void testRetrieveHandlesNullTargetGracefully() throws Exception {
        Field field = PublicSample.class.getDeclaredField("name");
        Accessor accessor = Accessor.createFieldAccessor(field, "any");
        // Passing null as target for an instance field should result in null (caught Throwable)
        assertNull("retrieve(null) should return null when field access throws", accessor.retrieve(null));
    }

    @Test
    public void testGenericFieldAccessor() throws Exception {
        Field field = GenericSample.class.getDeclaredField("strings");
        Accessor accessor = Accessor.createFieldAccessor(field, "gen");
        assertNotNull(accessor);

        Type generic = accessor.getGenericType();
        assertEquals("java.util.List<java.lang.String>", generic.getTypeName());

        // verify basic type information
        assertEquals(List.class, accessor.getFieldType());
        assertEquals(GenericSample.class, accessor.getDeclaringClass());
    }

    /* --------------------------------------------------------------------- *
     * Tests for method accessor creation and behaviour
     * --------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessor() throws Exception {
        Field field = PublicSample.class.getDeclaredField("name");
        Accessor accessor = Accessor.createMethodAccessor(field, "getName", "methodName");
        assertNotNull("Method accessor should be created", accessor);

        // method accessor specific checks
        assertTrue("isMethod should be true for method accessor", accessor.isMethod());
        assertEquals("getName", accessor.getFieldOrMethodName());
        assertEquals("methodName", accessor.getUniqueFieldName());
        assertTrue("isPublic should be true for method accessor (public method)", accessor.isPublic());

        // method handle should be non‑null
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull("MethodHandle should be present for method accessor", mh);

        // retrieve should invoke the method
        PublicSample instance = new PublicSample();
        Object result = accessor.retrieve(instance);
        assertEquals("publicName", result);
    }

    @Test
    public void testMethodAccessorWithPrivateMethodFailsGracefully() throws Exception {
        // PrivateSample has a public getter, but we will request a non‑existent method
        Field field = PrivateSample.class.getDeclaredField("id");
        Accessor accessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "bad");
        assertNull("Accessor should be null when method lookup fails", accessor);
    }

    /* --------------------------------------------------------------------- *
     * Tests for miscellaneous getters
     * --------------------------------------------------------------------- */

    @Test
    public void testAllGetterMethodsOnFieldAccessor() throws Exception {
        Field field = PublicSample.class.getDeclaredField("name");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueField");

        // Verify each getter returns the expected value
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(PublicSample.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getGenericType());
        assertEquals("name", accessor.getActualFieldName());
        assertEquals("uniqueField", accessor.getUniqueFieldName());
        assertEquals("name", accessor.getFieldOrMethodName());
        assertTrue(accessor.isPublic());
        assertFalse(accessor.isMethod());
        assertNotNull(accessor.getMethodHandle()); // field accessor uses a MethodHandle from unreflectGetter
    }

    @Test
    public void testAllGetterMethodsOnMethodAccessor() throws Exception {
        Field field = PublicSample.class.getDeclaredField("name");
        Accessor accessor = Accessor.createMethodAccessor(field, "getName", "uniqueMethod");

        assertEquals(String.class, accessor.getFieldType());
        assertEquals(PublicSample.class, accessor.getDeclaringClass());
        assertEquals(String.class, accessor.getGenericType());
        assertEquals("name", accessor.getActualFieldName()); // actual field name unchanged
        assertEquals("uniqueMethod", accessor.getUniqueFieldName());
        assertEquals("getName", accessor.getFieldOrMethodName());
        assertTrue(accessor.isPublic());
        assertTrue(accessor.isMethod());
        assertNotNull(accessor.getMethodHandle());
    }
}
