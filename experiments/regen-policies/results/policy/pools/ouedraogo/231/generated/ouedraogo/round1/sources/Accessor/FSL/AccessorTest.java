package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class AccessorTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes used by the tests                                        */
    /* ---------------------------------------------------------------------- */

    /** Simple public class with a public field and a public getter. */
    public static class PublicClass {
        public String publicField = "pub";
        private String privateField = "priv";

        public String getPublicField() {
            return publicField;
        }
    }

    /** Class with a private field (non‑public declaring class). */
    static class PackagePrivateClass {
        private String secret = "secret";

        public String getSecret() {
            return secret;
        }
    }

    /** Class whose getter deliberately throws an exception. */
    public static class ThrowingClass {
        public String value = "val";

        public String getValue() {
            throw new RuntimeException("boom");
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for createFieldAccessor                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateFieldAccessorPublicField() throws Exception {
        Field field = PublicClass.class.getDeclaredField("publicField");

        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePublic");

        // The accessor should be built around a MethodHandle (unreflectGetter works for public fields)
        assertNotNull("MethodHandle should be present for public field", accessor.getMethodHandle());
        assertEquals("publicField", accessor.getActualFieldName());
        assertEquals("publicField", accessor.getFieldOrMethodName());
        assertTrue("Field is public", accessor.isPublic());
        assertFalse("Accessor represents a field, not a method", accessor.isMethod());

        // retrieve should return the field value
        PublicClass instance = new PublicClass();
        assertEquals("pub", accessor.retrieve(instance));
    }

    @Test
    public void testCreateFieldAccessorPrivateField() throws Exception {
        Field field = PublicClass.class.getDeclaredField("privateField");

        Accessor accessor = Accessor.createFieldAccessor(field, "uniquePrivate");

        // Even though the field is private, the factory makes it accessible and creates a MethodHandle
        assertNotNull("MethodHandle should be created even for private field", accessor.getMethodHandle());
        assertEquals("privateField", accessor.getActualFieldName());
        assertEquals("privateField", accessor.getFieldOrMethodName());
        assertFalse("Private field should be reported as not public", accessor.isPublic());

        // retrieve should still return the private field value
        PublicClass instance = new PublicClass();
        assertEquals("priv", accessor.retrieve(instance));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for createMethodAccessor                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateMethodAccessorSuccess() throws Exception {
        // Use the public field as the "type holder" – its type matches the getter's return type.
        Field field = PublicClass.class.getDeclaredField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "getPublicField", "uniqueMethod");

        assertNotNull("Method accessor should be created when method exists", accessor);
        assertTrue("Accessor should be marked as a method", accessor.isMethod());
        assertTrue("Method accessor is always public", accessor.isPublic());
        assertEquals("getPublicField", accessor.getFieldOrMethodName());

        // The MethodHandle should be present
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull("MethodHandle must be present for method accessor", mh);

        // retrieve should invoke the getter method
        PublicClass instance = new PublicClass();
        assertEquals("pub", accessor.retrieve(instance));
    }

    @Test
    public void testCreateMethodAccessorMethodNotFound() throws Exception {
        Field field = PublicClass.class.getDeclaredField("publicField");
        Accessor accessor = Accessor.createMethodAccessor(field, "nonExistentMethod", "uniqueMissing");
        assertNull("Accessor should be null when method cannot be found", accessor);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for retrieve fallback when MethodHandle invocation fails           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRetrieveFallsBackToFieldWhenMethodHandleFails() throws Exception {
        // Obtain a MethodHandle that will throw an exception when invoked
        MethodHandle throwingHandle = MethodHandles.lookup()
                .findVirtual(ThrowingClass.class, "getValue", MethodType.methodType(String.class));

        // The field that holds the same value
        Field field = ThrowingClass.class.getDeclaredField("value");
        field.setAccessible(true);

        // Use reflection to invoke the private Accessor constructor
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(
                Field.class,
                MethodHandle.class,
                String.class,
                String.class,
                boolean.class,
                boolean.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(
                field,
                throwingHandle,
                "uniqueFallback",
                "getValue",
                true,
                true);   // isMethod = true

        // The MethodHandle will throw; retrieve should fall back to field.get()
        ThrowingClass instance = new ThrowingClass();
        assertEquals("val", accessor.retrieve(instance));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for the various accessor getters                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAccessorMetadataMethods() throws Exception {
        Field field = PackagePrivateClass.class.getDeclaredField("secret");
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueMeta");

        // Basic metadata
        assertEquals("secret", accessor.getActualFieldName());
        assertEquals("secret", accessor.getFieldOrMethodName());
        assertEquals("uniqueMeta", accessor.getUniqueFieldName());

        // Types
        assertEquals(String.class, accessor.getFieldType());
        assertEquals(PackagePrivateClass.class, accessor.getDeclaringClass());

        // Generic type (no generics used, should be the same as the raw type)
        Type generic = accessor.getGenericType();
        assertEquals(String.class, generic);

        // Public flag reflects the field's modifiers
        assertFalse(accessor.isPublic());
        assertFalse(accessor.isMethod());
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge case: ensure retrieve returns null on failure            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRetrieveReturnsNullOnException() throws Exception {
        // Create an accessor with a MethodHandle that throws a checked exception
        MethodHandle badHandle = MethodHandles.lookup()
                .findVirtual(Object.class, "toString", MethodType.methodType(String.class));

        // Use a field of an incompatible type (int) to force IllegalArgumentException
        class BadClass {
            public int number = 42;
        }
        Field field = BadClass.class.getDeclaredField("number");
        field.setAccessible(true);

        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(
                Field.class,
                MethodHandle.class,
                String.class,
                String.class,
                boolean.class,
                boolean.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(
                field,
                badHandle,
                "uniqueBad",
                "toString",
                true,
                true);

        // The method handle expects an Object instance, but we pass BadClass; it will throw.
        BadClass instance = new BadClass();
        assertNull("retrieve should return null when both MethodHandle and field access fail", accessor.retrieve(instance));
    }
}
