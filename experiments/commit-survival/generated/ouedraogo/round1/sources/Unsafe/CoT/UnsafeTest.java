package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.junit.Assume;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link Unsafe}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor behavior (successful creation or expected failure when {@code sun.misc.Unsafe}
 *       is not available).</li>
 *   <li>Normal operation of {@code allocateInstance(Class)}</li>
 *   <li>Edge‑case handling – {@code null} argument, primitive types, and reflection‑induced
 *       exceptions.</li>
 *   <li>Verification that the allocated instance is created *without* invoking the class
 *       constructor.</li>
 * </ul>
 *
 * The test class lives in the same package as {@code Unsafe} so it can access the package‑private
 * constructor.
 */
public class UnsafeTest {

    /**
     * Helper that tries to create an {@link Unsafe} instance.
     * If creation fails because {@code sun.misc.Unsafe} cannot be accessed, the test is
     * skipped using {@link Assume#assumeTrue(boolean)} – the remaining tests depend on a
     * working {@code Unsafe} instance.
     *
     * @return a usable {@code Unsafe} object
     */
    private Unsafe createUnsafeOrSkip() {
        try {
            Unsafe unsafe = new Unsafe();               // may throw JsonIoException
            assertNotNull("Unsafe instance should not be null", unsafe);
            return unsafe;
        } catch (JsonIoException e) {
            // The environment does not allow sun.misc.Unsafe – skip all tests that need it.
            Assume.assumeTrue("Skipping Unsafe tests because sun.misc.Unsafe is unavailable: " + e.getMessage(), false);
            return null; // unreachable
        } catch (InvocationTargetException e) {
            // Constructor declares InvocationTargetException – treat as failure as well.
            Assume.assumeTrue("Skipping Unsafe tests because constructor threw InvocationTargetException: " + e.getMessage(), false);
            return null; // unreachable
        }
    }

    // -----------------------------------------------------------------------
    // 1. Basic constructor test
    // -----------------------------------------------------------------------
    @Test
    public void testConstructorCreatesInstanceOrFailsGracefully() {
        try {
            Unsafe unsafe = new Unsafe();
            assertNotNull("Unsafe should be instantiated when sun.misc.Unsafe is available", unsafe);
        } catch (JsonIoException e) {
            // Expected on JDKs where sun.misc.Unsafe cannot be accessed.
            String msg = e.getMessage();
            assertTrue("Exception message should indicate inability to use sun.misc.Unsafe",
                    msg.contains("Unable to use sun.misc.Unsafe"));
        } catch (InvocationTargetException e) {
            fail("Constructor declared InvocationTargetException but threw it: " + e);
        }
    }

    // -----------------------------------------------------------------------
    // 2. Normal allocateInstance usage
    // -----------------------------------------------------------------------
    /**
     * Simple POJO whose constructor toggles a static flag.  The flag allows us to prove that
     * {@code Unsafe.allocateInstance} does *not* invoke the constructor.
     */
    public static class SimplePojo {
        static boolean constructorInvoked = false;

        public SimplePojo() {
            constructorInvoked = true;
        }
    }

    @Test
    public void testAllocateInstanceCreatesObjectWithoutCallingConstructor() {
        Unsafe unsafe = createUnsafeOrSkip();

        // reset flag before allocation
        SimplePojo.constructorInvoked = false;

        Object obj = unsafe.allocateInstance(SimplePojo.class);
        assertNotNull("allocateInstance should return a non‑null object", obj);
        assertTrue("Returned object should be an instance of SimplePojo", obj instanceof SimplePojo);
        assertFalse("Constructor of SimplePojo must NOT have been invoked", SimplePojo.constructorInvoked);
    }

    // -----------------------------------------------------------------------
    // 3. Edge cases – null and primitive types
    // -----------------------------------------------------------------------
    @Test
    public void testAllocateInstanceWithNullClassThrowsJsonIoException() {
        Unsafe unsafe = createUnsafeOrSkip();

        try {
            unsafe.allocateInstance(null);
            fail("Calling allocateInstance(null) must throw JsonIoException");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("null"));
        }
    }

    @Test
    public void testAllocateInstanceWithPrimitiveClassThrowsJsonIoException() {
        Unsafe unsafe = createUnsafeOrSkip();

        try {
            unsafe.allocateInstance(int.class);
            fail("Calling allocateInstance with a primitive type must throw JsonIoException");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("int"));
        }
    }

    // -----------------------------------------------------------------------
    // 4. Simulating internal reflection failures
    // -----------------------------------------------------------------------
    /**
     * Helper that replaces the private final {@code allocateInstance} Method inside an {@link Unsafe}
     * instance with a custom Method that throws the supplied exception when invoked.
     *
     * @param unsafe the Unsafe instance to tamper with
     * @param methodToInject a Method that, when called, throws the desired exception
     */
    private void injectAllocateInstanceMethod(Unsafe unsafe, Method methodToInject) throws Exception {
        Field methodField = Unsafe.class.getDeclaredField("allocateInstance");
        methodField.setAccessible(true);
        methodField.set(unsafe, methodToInject);
    }

    /**
     * Dummy class used solely to provide a Method that throws a checked exception.
     */
    public static class Thrower {
        public static Object alwaysThrows() throws IllegalAccessException {
            throw new IllegalAccessException("simulated illegal access");
        }

        public static Object throwsInvocationTarget() throws InvocationTargetException {
            throw new InvocationTargetException(new IllegalArgumentException("inner cause"));
        }
    }

    @Test
    public void testAllocateInstanceHandlesIllegalAccessException() throws Exception {
        Unsafe unsafe = createUnsafeOrSkip();

        // Obtain the Method that throws IllegalAccessException
        Method badMethod = Thrower.class.getMethod("alwaysThrows");
        // Replace the internal allocateInstance Method with the bad one
        injectAllocateInstanceMethod(unsafe, badMethod);

        try {
            unsafe.allocateInstance(String.class);
            fail("Expected JsonIoException due to IllegalAccessException from injected method");
        } catch (JsonIoException e) {
            assertTrue("Root cause should be IllegalAccessException",
                    e.getCause() instanceof IllegalAccessException);
            assertEquals("simulated illegal access", e.getCause().getMessage());
        }
    }

    @Test
    public void testAllocateInstanceHandlesInvocationTargetExceptionWithCause() throws Exception {
        Unsafe unsafe = createUnsafeOrSkip();

        // Obtain the Method that throws InvocationTargetException with a cause
        Method badMethod = Thrower.class.getMethod("throwsInvocationTarget");
        injectAllocateInstanceMethod(unsafe, badMethod);

        try {
            unsafe.allocateInstance(String.class);
            fail("Expected JsonIoException due to InvocationTargetException from injected method");
        } catch (JsonIoException e) {
            // The Unsafe class unwraps the cause if present
            assertTrue("Root cause should be IllegalArgumentException (the inner cause)",
                    e.getCause() instanceof IllegalArgumentException);
            assertEquals("inner cause", e.getCause().getMessage());
        }
    }

    // -----------------------------------------------------------------------
    // 5. Verify that JsonIoException wraps unexpected RuntimeException
    // -----------------------------------------------------------------------
    public static class RuntimeThrower {
        public static Object throwRuntime() {
            throw new RuntimeException("unexpected runtime");
        }
    }

    @Test
    public void testAllocateInstanceWrapsUnexpectedRuntimeException() throws Exception {
        Unsafe unsafe = createUnsafeOrSkip();

        Method runtimeMethod = RuntimeThrower.class.getMethod("throwRuntime");
        injectAllocateInstanceMethod(unsafe, runtimeMethod);

        try {
            unsafe.allocateInstance(Object.class);
            fail("Expected JsonIoException due to RuntimeException from injected method");
        } catch (JsonIoException e) {
            assertTrue("Cause should be the original RuntimeException",
                    e.getCause() instanceof RuntimeException);
            assertEquals("unexpected runtime", e.getCause().getMessage());
        }
    }
}
