package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Accessor_retrieve_Test {

    private static MethodHandles.Lookup lookup;

    private static MethodHandles.Lookup LOOKUP;

    static class SimplePojo {

        public int value = 42;

        public int getValue() {
            return value;
        }
    }

    static class ThrowingPojo {

        public int value = 99;

        public int fail() {
            throw new RuntimeException("intentional failure");
        }
    }

    /**
     * Simple POJO used for the “happy path” where the method handle succeeds.
     */
    static class TestClass {

        public int value = 42;

        public int getValue() {
            return value;
        }

        public int getException() {
            throw new RuntimeException("intentional failure");
        }

        public int getBad() {
            throw new RuntimeException("bad method");
        }
    }

    /**
     * POJO with a private field that is *not* made accessible – used to trigger
     * IllegalAccessException when the field is accessed directly.
     */
    static class PrivateFieldPojo {

        // not accessible without setAccessible(true)
        private int value = 7;

        public int getBad() {
            throw new RuntimeException("bad method");
        }
    }

    /**
     * Unrelated class – used to provoke IllegalArgumentException when the field
     * belongs to a different declaring class.
     */
    static class UnrelatedClass {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Obtain a Lookup with private access for the test package.
        lookup = MethodHandles.lookup();
        // Obtain a Lookup with private access for the test package.
        LOOKUP = MethodHandles.lookup();
    }

    /**
     * Helper that creates an {@link Accessor} instance via the private constructor.
     */
    private Accessor createAccessor(Field field, MethodHandle methodHandle, String uniqueFieldName, String fieldOrMethodName, boolean isPublic, boolean isMethod) throws Exception {
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class, String.class, String.class, boolean.class, boolean.class);
        ctor.setAccessible(true);
        return ctor.newInstance(field, methodHandle, uniqueFieldName, fieldOrMethodName, isPublic, isMethod);
    }

    @Test
    void retrieve_usesMethodHandleWhenItSucceeds() throws Exception {
        SimplePojo pojo = new SimplePojo();
        // Field (fallback) – not used in this test but required by constructor.
        Field field = SimplePojo.class.getDeclaredField("value");
        field.setAccessible(true);
        // MethodHandle that returns the value via the getter.
        MethodHandle mh = lookup.findVirtual(SimplePojo.class, "getValue", MethodType.methodType(int.class));
        Accessor accessor = createAccessor(field, mh, "uniqueValue", "getValue", true, true);
        Object result = accessor.retrieve(pojo);
        assertEquals(42, result);
    }

    @Test
    void retrieve_fallsBackToFieldWhenMethodHandleFails() throws Exception {
        ThrowingPojo pojo = new ThrowingPojo();
        // Field that holds the actual value.
        Field field = ThrowingPojo.class.getDeclaredField("value");
        field.setAccessible(true);
        // MethodHandle that throws.
        MethodHandle failingMh = lookup.findVirtual(ThrowingPojo.class, "fail", MethodType.methodType(int.class));
        Accessor accessor = createAccessor(field, failingMh, "uniqueValue", "fail", true, true);
        Object result = accessor.retrieve(pojo);
        // Fallback to field should give the value 99.
        assertEquals(99, result);
    }

    @Test
    void retrieve_usesFieldWhenNoMethodHandleProvided() throws Exception {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("value");
        field.setAccessible(true);
        // No MethodHandle (null) – accessor works as a plain field accessor.
        Accessor accessor = createAccessor(field, null, "uniqueValue", "value", true, false);
        Object result = accessor.retrieve(pojo);
        assertEquals(42, result);
    }

    @Test
    void retrieve_returnsNullWhenBothMethodHandleAndFieldFail() throws Exception {
        SimplePojo pojo = new SimplePojo();
        // Field that will be made inaccessible to force IllegalAccessException.
        Field field = SimplePojo.class.getDeclaredField("value");
        // Do NOT set accessible – the default (package‑private) field is not accessible from here.
        // This will cause field.get to throw an IllegalAccessException.
        // MethodHandle that throws a checked exception.
        MethodHandle failingMh = lookup.findVirtual(SimplePojo.class, "failMethod", MethodType.methodType(void.class));
        // The above method does not exist; we create a dummy handle that always throws.
        // Using a lambda via MethodHandles.constant to produce a handle that throws.
        MethodHandle alwaysThrow = MethodHandles.throwException(void.class, RuntimeException.class).bindTo(new RuntimeException("forced failure"));
        Accessor accessor = createAccessor(field, alwaysThrow, "uniqueValue", "nonExistent", true, true);
        Object result = accessor.retrieve(pojo);
        assertNull(result);
    }

    /**
     * Group: retrieve with methodHandle present – successful method invocation.
     *
     * The accessor is built for the public method {@code getValue()}.
     * The method handle invocation succeeds, so {@code retrieve} must return the
     * method result (42) without falling back to field access.
     */
    @Test
    void retrieve_withMethodHandlePresent_successfulInvocation() throws Exception {
        TestClass target = new TestClass();
        // Field is required by the constructor but will never be used.
        Field field = TestClass.class.getDeclaredField("value");
        field.setAccessible(true);
        // MethodHandle for the getter that returns 42.
        MethodHandle mh = LOOKUP.findVirtual(TestClass.class, "getValue", MethodType.methodType(int.class));
        Accessor accessor = createAccessor(field, mh, "uniqueValue", "getValue", true, true);
        Object result = accessor.retrieve(target);
        assertEquals(42, result, "MethodHandle should return the getter's value");
    }

    /**
     * Group: retrieve with methodHandle present – invocation throws exception,
     * fallback succeeds.
     *
     * The accessor is built for a method that always throws.  The method handle
     * fails, so {@code retrieve} must fall back to {@code Field.get} and return
     * the underlying field value (7).
     */
    @Test
    void retrieve_withMethodHandlePresent_fallbackToField() throws Exception {
        PrivateFieldPojo target = new PrivateFieldPojo();
        // The underlying field (private) – we make it accessible so the fallback works.
        Field field = PrivateFieldPojo.class.getDeclaredField("value");
        field.setAccessible(true);
        // MethodHandle that throws when invoked.
        MethodHandle mh = LOOKUP.findVirtual(PrivateFieldPojo.class, "getBad", MethodType.methodType(int.class));
        Accessor accessor = createAccessor(field, mh, "uniqueValue", "getBad", true, true);
        Object result = accessor.retrieve(target);
        assertEquals(7, result, "Fallback to field should return the private field's value");
    }

    /**
     * Group: retrieve with methodHandle present – both invocation and fallback fail.
     *
     * The method handle throws, and the field is private *and not* made accessible,
     * causing {@code Field.get} to throw {@link IllegalAccessException}.  The outer
     * catch should swallow the exception and {@code retrieve} must return {@code null}.
     */
    @Test
    void retrieve_withMethodHandlePresent_bothFailReturnsNull() throws Exception {
        PrivateFieldPojo target = new PrivateFieldPojo();
        // Private field – deliberately NOT made accessible.
        Field field = PrivateFieldPojo.class.getDeclaredField("value");
        // field.setAccessible(false); // default, keep it inaccessible.
        // MethodHandle that throws (use the same throwing method as above).
        MethodHandle mh = LOOKUP.findVirtual(PrivateFieldPojo.class, "getBad", MethodType.methodType(int.class));
        Accessor accessor = createAccessor(field, mh, "uniqueValue", "getBad", true, true);
        Object result = accessor.retrieve(target);
        assertNull(result, "When both method handle and field access fail, retrieve should return null");
    }

    /**
     * Group: retrieve with methodHandle absent – field access throws IllegalAccessException.
     *
     * The accessor is created for a private field without calling {@code setAccessible(true)}.
     * Accessing the field should raise {@link IllegalAccessException} and {@code retrieve}
     * must return {@code null}.
     */
    @Test
    void retrieve_withoutMethodHandle_fieldIllegalAccessExceptionReturnsNull() throws Exception {
        PrivateFieldPojo target = new PrivateFieldPojo();
        // Private field – do NOT make it accessible.
        Field field = PrivateFieldPojo.class.getDeclaredField("value");
        // No setAccessible(true)
        Accessor accessor = createAccessor(field, null, "uniqueValue", "value", false, false);
        Object result = accessor.retrieve(target);
        assertNull(result, "IllegalAccessException should be caught and result in null");
    }

    /**
     * Group: retrieve with methodHandle absent – field access throws IllegalArgumentException.
     *
     * The accessor is built for a field declared in {@link TestClass}, but we pass an
     * instance of {@link UnrelatedClass}.  This causes {@code Field.get} to throw
     * {@link IllegalArgumentException}, which should be caught and lead to a {@code null}
     * return value.
     */
    @Test
    void retrieve_withoutMethodHandle_fieldIllegalArgumentExceptionReturnsNull() throws Exception {
        // Field declared in TestClass.
        Field field = TestClass.class.getDeclaredField("value");
        field.setAccessible(true);
        Accessor accessor = createAccessor(field, null, "uniqueValue", "value", true, false);
        UnrelatedClass unrelated = new UnrelatedClass();
        Object result = accessor.retrieve(unrelated);
        assertNull(result, "IllegalArgumentException should be caught and result in null");
    }

    /**
     * Group: retrieve with methodHandle present – invocation throws NullPointerException
     * and fallback also fails.
     *
     * The accessor is built for an instance method.  Calling {@code retrieve(null)}
     * causes the method handle to throw {@link NullPointerException}.  The fallback
     * {@code field.get(null)} also throws {@link NullPointerException}.  The outer
     * catch returns {@code null}.
     */
    @Test
    void retrieve_withMethodHandlePresent_targetIsNullReturnsNull() throws Exception {
        // Use TestClass's public field for the fallback (still instance field).
        Field field = TestClass.class.getDeclaredField("value");
        field.setAccessible(true);
        // MethodHandle for the getter – invoking it with null will NPE.
        MethodHandle mh = LOOKUP.findVirtual(TestClass.class, "getValue", MethodType.methodType(int.class));
        Accessor accessor = createAccessor(field, mh, "uniqueValue", "getValue", true, true);
        Object result = accessor.retrieve(null);
        assertNull(result, "Null target should cause both method handle and field access to fail, returning null");
    }
}
