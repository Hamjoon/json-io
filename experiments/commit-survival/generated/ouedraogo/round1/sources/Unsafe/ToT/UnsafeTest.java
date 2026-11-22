package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UnsafeTest {

    /**
     * Helper class whose constructor throws an AssertionError.
     * If the constructor is invoked, the test should fail.
     */
    public static class ConstructorThrows {
        static boolean ctorCalled = false;

        public ConstructorThrows() {
            ctorCalled = true;
            throw new AssertionError("Constructor must not be called");
        }
    }

    /**
     * Verify that {@link Unsafe#allocateInstance(Class)} creates an instance of the requested
     * class without invoking its constructor. The test class above throws an error if its
     * constructor runs, so successful allocation proves the unsafe path.
     */
    @Test
    public void testAllocateInstanceCreatesObjectWithoutCallingConstructor() throws Exception {
        // Ensure the flag is reset before the test
        ConstructorThrows.ctorCalled = false;

        Unsafe unsafe = new Unsafe(); // may throw JsonIoException if sun.misc.Unsafe is unavailable
        Object obj = unsafe.allocateInstance(ConstructorThrows.class);

        assertNotNull("allocateInstance should not return null", obj);
        assertTrue("Returned object must be instance of ConstructorThrows",
                obj instanceof ConstructorThrows);
        assertFalse("Constructor of ConstructorThrows must NOT have been called",
                ConstructorThrows.ctorCalled);
    }

    /**
     * Passing {@code null} as the class argument must result in a {@link JsonIoException}
     * with a clear message that includes the word “null”.
     */
    @Test
    public void testAllocateInstanceWithNullClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException for null class argument");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("null"));
        }
    }

    /**
     * Passing a primitive type (e.g., {@code int.class}) should also result in a
     * {@link JsonIoException}. The underlying {@code Unsafe.allocateInstance} will
     * throw an {@link IllegalArgumentException}, which is wrapped by the method.
     */
    @Test
    public void testAllocateInstanceWithPrimitiveClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(int.class);
            fail("Expected JsonIoException for primitive class argument");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("int"));
            // The cause should be IllegalArgumentException
            assertThat(e.getCause(), instanceOf(IllegalArgumentException.class));
        }
    }

    /**
     * Verify that the {@link Unsafe} constructor itself throws a {@link JsonIoException}
     * when the internal “sun.misc.Unsafe” class cannot be loaded. This is simulated by
     * using a custom class loader that deliberately hides the class.
     */
    @Test
    public void testUnsafeConstructorFailsWhenSunMiscUnsafeMissing() throws Exception {
        // Create a ClassLoader that delegates to the parent but hides "sun.misc.Unsafe"
        ClassLoader hidingLoader = new ClassLoader(Unsafe.class.getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if ("sun.misc.Unsafe".equals(name)) {
                    throw new ClassNotFoundException("Simulated missing sun.misc.Unsafe");
                }
                return super.loadClass(name, resolve);
            }
        };

        // Use reflection to invoke the Unsafe constructor with the custom loader
        try {
            java.lang.reflect.Constructor<Unsafe> ctor = Unsafe.class.getConstructor();
            // Temporarily set the thread context class loader to our hiding loader
            ClassLoader previous = Thread.currentThread().getContextClassLoader();
            Thread.currentThread().setContextClassLoader(hidingLoader);
            try {
                ctor.newInstance();
                fail("Expected JsonIoException because sun.misc.Unsafe is not visible");
            } catch (java.lang.reflect.InvocationTargetException ite) {
                Throwable cause = ite.getCause();
                assertThat(cause, instanceOf(JsonIoException.class));
                assertThat(cause.getMessage(), containsString("Unable to use sun.misc.Unsafe"));
            } finally {
                Thread.currentThread().setContextClassLoader(previous);
            }
        } catch (NoSuchMethodException e) {
            // Should never happen – Unsafe has a public no‑arg constructor
            throw new RuntimeException(e);
        }
    }
}
