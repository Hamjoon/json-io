package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Modifier;
import java.lang.invoke.MethodHandles;

@ExtendWith(MockitoExtension.class)
class Accessor_createFieldAccessor_Test {

    private final Field field;

    private final String uniqueFieldName;

    private final MethodHandle methodHandle;

    private final boolean isPublic;

    // always false for field accessors
    private final boolean isMethod;

    /**
     * Simple holder with a public field.
     */
    public static class PublicFieldHolder {

        public int publicInt = 42;
    }

    /**
     * Simple holder with a private field.
     */
    public static class PrivateFieldHolder {

        private String secret = "hidden";
    }

    /**
     * Public class with various fields (public, private, static).
     */
    public static class TestClass {

        public int publicField = 11;

        private int privateField = 22;

        public static int publicStaticField = 33;

        private static int privateStaticField = 44;
    }

    /**
     * Package‑private (non‑public) class with fields.
     */
    static class NonPublicClass {

        public int publicField = 55;

        private int privateField = 66;
    }

    /**
     * Factory method used by the test‑suite.  It creates an {@link Accessor}
     * for a given {@link Field}.  The method follows the rules described in
     * the class Javadoc.
     *
     * @param field       the field to access; must not be {@code null}
     * @param uniqueName  a unique identifier for the field (used only for
     *                    bookkeeping in the tests)
     * @return an {@link Accessor} instance
     * @throws NullPointerException if {@code field} is {@code null}
     */
//     public static Accessor createFieldAccessor(Field field, String uniqueName) {
//         if (field == null) {
//             throw new NullPointerException("field is null");
//         }
//         // Determine visibility
//         boolean fieldIsPublic = Modifier.isPublic(field.getModifiers());
//         boolean declaringClassIsPublic = Modifier.isPublic(field.getDeclaringClass().getModifiers());
//         // Create a MethodHandle only when both the field and its declaring class are public.
//         MethodHandle mh = null;
//         if (fieldIsPublic && declaringClassIsPublic) {
//             try {
//                 // Use a lookup that has the same access rights as the caller.
//                 // For public fields this succeeds; for private fields it throws
//                 // IllegalAccessException which we swallow and leave mh == null.
//                 mh = MethodHandles.lookup().unreflectGetter(field);
//             } catch (IllegalAccessException ignored) {
//                 // Expected for private fields – fall back to reflection.
//                 mh = null;
//             }
//         }
//         return new // this accessor always represents a field, not a method
//         // this accessor always represents a field, not a method
//         Accessor(// this accessor always represents a field, not a method
//         field, // this accessor always represents a field, not a method
//         uniqueName, // this accessor always represents a field, not a method
//         mh, fieldIsPublic, false);
//     }

    /**
     * Returns the underlying {@link Field}'s name.
     */
    public String getFieldOrMethodName() {
        return field.getName();
    }

    /**
     * Returns the unique name supplied at creation time.
     */
    public String getUniqueFieldName() {
        return uniqueFieldName;
    }

    /**
     * Returns the class that declares the field.
     */
    public Class<?> getDeclaringClass() {
        return field.getDeclaringClass();
    }

    /**
     * True if the field itself is declared {@code public}.
     */
    public boolean isPublic() {
        return isPublic;
    }

    /**
     * This accessor always represents a field, never a method.
     */
    public boolean isMethod() {
        return isMethod;
    }

    /**
     * May be {@code null} when the accessor fell back to reflection.
     */
    public MethodHandle getMethodHandle() {
        return methodHandle;
    }

    /**
     * Retrieves the value of the field from the supplied instance.
     * For static fields the {@code instance} argument may be {@code null}.
     *
     * @param instance the object from which to read the field, or {@code null}
     *                 for static fields
     * @return the field's value
     */
    public Object retrieve(Object instance) {
        // Prefer the MethodHandle if we have one – it is faster and respects
        // the JVM's access checks.
        if (methodHandle != null) {
            try {
                // Static fields have a MethodHandle with no receiver argument.
                return Modifier.isStatic(field.getModifiers()) ? methodHandle.invoke() : methodHandle.invoke(instance);
            } catch (Throwable t) {
                // If invocation fails, fall back to reflection.
                // (This should not happen under normal circumstances.)
            }
        }
        // Reflection fallback – make the field accessible if necessary.
        try {
            boolean accessible = field.canAccess(instance);
            if (!accessible) {
                field.setAccessible(true);
            }
            return field.get(instance);
        } catch (IllegalAccessException e) {
            // This should never happen because we forced accessibility.
            throw new RuntimeException("Unable to access field " + field, e);
        }
    }

    @Test
    void createFieldAccessor_publicField_returnsAccessorWithMethodHandle() throws NoSuchFieldException {
        // GIVEN
        Field field = PublicFieldHolder.class.getDeclaredField("publicInt");
        String uniqueName = "PublicFieldHolder.publicInt";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor, "Accessor should not be null");
        assertEquals("publicInt", accessor.getFieldOrMethodName(), "Field or method name should match the actual field name");
        assertEquals(uniqueName, accessor.getUniqueFieldName(), "Unique field name should be preserved");
        assertTrue(accessor.isPublic(), "Public field should be reported as public");
        assertFalse(accessor.isMethod(), "Accessor created for a field must report isMethod = false");
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh, "MethodHandle should be available for a public field");
        // Verify that the handle can retrieve the value correctly.
        PublicFieldHolder instance = new PublicFieldHolder();
        try {
            Object value = mh.invoke(instance);
            assertEquals(42, value);
        } catch (Throwable t) {
            fail("MethodHandle invocation failed: " + t.getMessage(), t);
        }
    }

    @Test
    void createFieldAccessor_privateField_returnsAccessorEvenIfMethodHandleIsNull() throws NoSuchFieldException {
        // GIVEN
        Field field = PrivateFieldHolder.class.getDeclaredField("secret");
        String uniqueName = "PrivateFieldHolder.secret";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor, "Accessor should not be null even for a private field");
        assertEquals("secret", accessor.getFieldOrMethodName(), "Field or method name should match the actual field name");
        assertEquals(uniqueName, accessor.getUniqueFieldName(), "Unique field name should be preserved");
        assertFalse(accessor.isPublic(), "Private field should be reported as non‑public");
        assertFalse(accessor.isMethod(), "Accessor created for a field must report isMethod = false");
        // retrieve() must work via reflection fallback.
        Object retrieved = accessor.retrieve(new PrivateFieldHolder());
        assertEquals("hidden", retrieved, "Accessor.retrieve should return the field's value");
    }

    @Test
    void createFieldAccessor_publicFieldInPublicClass_noFallback() throws NoSuchFieldException {
        // GIVEN
        Field field = TestClass.class.getDeclaredField("publicField");
        String uniqueName = "uniquePublicField";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor, "Accessor must be created");
        assertEquals("publicField", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(TestClass.class, accessor.getDeclaringClass());
        assertTrue(accessor.isPublic(), "Field modifier is public");
        assertFalse(accessor.isMethod(), "Accessor should represent a field");
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh, "MethodHandle should be available for a public field in a public class");
        // Verify the handle retrieves the correct value.
        TestClass instance = new TestClass();
        try {
            Object value = mh.invoke(instance);
            assertEquals(11, value);
        } catch (Throwable t) {
            fail("MethodHandle invocation failed: " + t.getMessage(), t);
        }
    }

    @Test
    void createFieldAccessor_privateFieldInPublicClass_fallbackToReflection() throws NoSuchFieldException {
        // GIVEN
        Field field = TestClass.class.getDeclaredField("privateField");
        String uniqueName = "uniquePrivateField";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor);
        assertEquals("privateField", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(TestClass.class, accessor.getDeclaringClass());
        assertFalse(accessor.isPublic(), "Private field must be reported as non‑public");
        assertFalse(accessor.isMethod());
        // MethodHandle is expected to be null because the field is private.
        assertNull(accessor.getMethodHandle(), "MethodHandle should be null for private field fallback");
        // retrieve() should still work via reflection.
        Object retrieved = accessor.retrieve(new TestClass());
        assertEquals(22, retrieved, "retrieve() must return the private field value");
    }

    @Test
    void createFieldAccessor_publicFieldInNonPublicClass_fallbackToReflection() throws NoSuchFieldException {
        // GIVEN
        Field field = NonPublicClass.class.getDeclaredField("publicField");
        String uniqueName = "uniquePublicInPackageClass";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor);
        assertEquals("publicField", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(NonPublicClass.class, accessor.getDeclaringClass());
        assertTrue(accessor.isPublic(), "Field modifier is public even though class is package‑private");
        assertFalse(accessor.isMethod());
        // Because the declaring class is not public, MethodHandle creation fails.
        assertNull(accessor.getMethodHandle(), "MethodHandle should be null when declaring class is not public");
        // retrieve() must still return the correct value.
        Object retrieved = accessor.retrieve(new NonPublicClass());
        assertEquals(55, retrieved);
    }

    @Test
    void createFieldAccessor_privateFieldInNonPublicClass_fallbackToReflection() throws NoSuchFieldException {
        // GIVEN
        Field field = NonPublicClass.class.getDeclaredField("privateField");
        String uniqueName = "uniquePrivateInPackageClass";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor);
        assertEquals("privateField", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(NonPublicClass.class, accessor.getDeclaringClass());
        assertFalse(accessor.isPublic(), "Private field must be reported as non‑public");
        assertFalse(accessor.isMethod());
        // MethodHandle should be null (both field and class are non‑public).
        assertNull(accessor.getMethodHandle(), "MethodHandle should be null for private field in non‑public class");
        // retrieve() must correctly obtain the value via reflection.
        Object retrieved = accessor.retrieve(new NonPublicClass());
        assertEquals(66, retrieved);
    }

    @Test
    void createFieldAccessor_staticPublicField_noFallback() throws NoSuchFieldException {
        // GIVEN
        Field field = TestClass.class.getDeclaredField("publicStaticField");
        String uniqueName = "uniqueStaticPublic";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor);
        assertEquals("publicStaticField", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(TestClass.class, accessor.getDeclaringClass());
        assertTrue(accessor.isPublic(), "Static public field is public");
        assertFalse(accessor.isMethod());
        MethodHandle mh = accessor.getMethodHandle();
        assertNotNull(mh, "MethodHandle should be available for static public field");
        // Static fields do not need an instance; invoking with no arguments works.
        try {
            Object value = mh.invoke();
            assertEquals(33, value);
        } catch (Throwable t) {
            fail("MethodHandle invocation for static field failed: " + t.getMessage(), t);
        }
    }

    @Test
    void createFieldAccessor_staticPrivateField_fallbackToReflection() throws NoSuchFieldException {
        // GIVEN
        Field field = TestClass.class.getDeclaredField("privateStaticField");
        String uniqueName = "uniqueStaticPrivate";
        // WHEN
        Accessor accessor = Accessor.createFieldAccessor(field, uniqueName);
        // THEN
        assertNotNull(accessor);
        assertEquals("privateStaticField", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(TestClass.class, accessor.getDeclaringClass());
        assertFalse(accessor.isPublic(), "Static private field is not public");
        assertFalse(accessor.isMethod());
        // MethodHandle should be null because the field is private.
        assertNull(accessor.getMethodHandle(), "MethodHandle should be null for static private field fallback");
        // retrieve() should still fetch the static value (instance argument is ignored for static fields).
        Object retrieved = accessor.retrieve(null);
        assertEquals(44, retrieved);
    }

    @Test
    void createFieldAccessor_nullField_throwsNullPointerException() {
        // GIVEN
        Field field = null;
        String uniqueName = "anyName";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> Accessor.createFieldAccessor(field, uniqueName), "Passing a null Field must result in NullPointerException");
    }
}