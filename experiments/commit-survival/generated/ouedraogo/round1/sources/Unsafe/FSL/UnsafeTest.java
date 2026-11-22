package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;

public class UnsafeTest {

    /**
     * Verify that the {@link Unsafe} constructor either succeeds (when the JDK provides
     * {@code sun.misc.Unsafe}) or fails with a {@link JsonIoException} that contains the
     * expected error text.  The test must not depend on a specific JDK implementation;
     * it simply asserts that the behaviour matches one of the two documented outcomes.
     */
    @Test
    public void testUnsafeConstructorBehaviour() {
        try {
            Unsafe unsafe = new Unsafe();
            assertNotNull("Unsafe instance should be created when sun.misc.Unsafe is available", unsafe);
        } catch (JsonIoException e) {
            // In JDKs where sun.misc.Unsafe cannot be accessed we expect a JsonIoException.
            String msg = e.getMessage();
            assertNotNull("Exception message must not be null", msg);
            assertTrue("Exception message should mention sun.misc.Unsafe",
                    msg.contains("sun.misc.Unsafe"));
        } catch (Throwable t) {
            fail("Unexpected throwable type: " + t);
        }
    }

    /**
     * A simple class with a private constructor that throws an exception.
     * If {@link Unsafe#allocateInstance(Class)} works correctly the constructor must
     * not be executed, therefore no exception should be observed.
     */
    private static final class ClassWithThrowingConstructor {
        static boolean constructorInvoked = false;

        private ClassWithThrowingConstructor() {
            constructorInvoked = true;
            throw new RuntimeException("Constructor should not be called");
        }
    }

    /**
     * Verify that {@code allocateInstance} creates an instance without invoking the
     * class constructor.  The test asserts that the static flag in the class above
     * remains {@code false} after allocation.
     */
    @Test
    public void testAllocateInstanceDoesNotInvokeConstructor() throws Exception {
        Unsafe unsafe = new Unsafe();

        // Reset flag in case other tests have touched it.
        ClassWithThrowingConstructor.constructorInvoked = false;

        Object instance = unsafe.allocateInstance(ClassWithThrowingConstructor.class);
        assertNotNull("allocateInstance should return a non‑null object", instance);
        assertTrue("Returned object must be of the expected type",
                instance instanceof ClassWithThrowingConstructor);
        assertFalse("Constructor must not have been invoked", ClassWithThrowingConstructor.constructorInvoked);
    }

    /**
     * An abstract class – {@code Unsafe.allocateInstance} cannot create an instance of it
     * because the underlying {@code sun.misc.Unsafe} will throw an {@link InstantiationException}.
     * The wrapper must translate that into a {@link JsonIoException}.
     */
    private static abstract class AbstractTestClass {
        // no body needed
    }

    @Test
    public void testAllocateInstanceAbstractClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(AbstractTestClass.class);
            fail("Expected JsonIoException when allocating an abstract class");
        } catch (JsonIoException e) {
            // The cause should be an InstantiationException (or a subclass thereof)
            Throwable cause = e.getCause();
            assertNotNull("JsonIoException must have a cause", cause);
            assertTrue("Cause should be InstantiationException",
                    cause instanceof InstantiationException);
            // Verify that the message mentions the class name
            assertTrue(e.getMessage().contains(AbstractTestClass.class.getName()));
        }
    }

    /**
     * Passing {@code null} as the target class must result in a {@link JsonIoException}
     * because the underlying reflective call cannot accept a null argument.
     */
    @Test
    public void testAllocateInstanceNullClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException when allocating with a null class");
        } catch (JsonIoException e) {
            // The message should contain the literal word "null"
            assertTrue("Message should contain the word 'null'", e.getMessage().contains("null"));
            // The cause is typically an IllegalArgumentException from reflection
            Throwable cause = e.getCause();
            assertNotNull("Cause must not be null", cause);
            assertTrue("Cause should be IllegalArgumentException",
                    cause instanceof IllegalArgumentException);
        }
    }

    /**
     * A class without a default (no‑arg) constructor, but with a private constructor that
     * sets a flag when it is called.  This test demonstrates that {@code allocateInstance}
     * bypasses constructor selection entirely.
     */
    private static final class NoDefaultConstructor {
        static boolean ctorCalled = false;

        private NoDefaultConstructor() {
            ctorCalled = true;
        }
    }

    @Test
    public void testAllocateInstanceWithNoDefaultConstructor() throws Exception {
        Unsafe unsafe = new Unsafe();

        // Ensure flag is cleared before allocation
        NoDefaultConstructor.ctorCalled = false;

        Object obj = unsafe.allocateInstance(NoDefaultConstructor.class);
        assertNotNull("allocateInstance should return a non‑null instance", obj);
        assertTrue("Instance must be of the expected type",
                obj instanceof NoDefaultConstructor);
        assertFalse("Constructor must not have been executed", NoDefaultConstructor.ctorCalled);
    }
}
