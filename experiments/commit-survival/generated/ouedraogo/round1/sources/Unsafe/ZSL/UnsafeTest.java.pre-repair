package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import static org.junit.Assert.*;

public class UnsafeTest {

    /**
     * Simple POJO whose constructor deliberately throws an exception.
     * The field is initialized to a non‑default value so that we can verify
     * that {@link Unsafe#allocateInstance(Class)} does **not** run the constructor
     * (or any field initializers that are part of the constructor).
     */
    public static class TestClass {
        private int number = 42;   // set in field initializer, normally executed by constructor

        public TestClass() {
            // If this constructor is ever called the test must fail.
            throw new RuntimeException("Constructor should not be invoked by Unsafe.allocateInstance");
        }

        public int getNumber() {
            return number;
        }
    }

    /**
     * Verify that {@code allocateInstance} creates an object without invoking its constructor.
     * The constructor of {@link TestClass} throws an exception, so successful creation
     * proves that the constructor was bypassed. Additionally we assert that the field
     * retains its default value (0) because field initializers are also skipped.
     */
    @Test
    public void testAllocateInstanceCreatesObjectWithoutConstructor() throws Exception {
        Unsafe unsafe = new Unsafe();

        Object raw = unsafe.allocateInstance(TestClass.class);
        assertNotNull("allocateInstance should return a non‑null object", raw);
        assertTrue("Returned object must be an instance of TestClass", raw instanceof TestClass);

        TestClass instance = (TestClass) raw;
        // The constructor (and its field initializer) was not run, so number should be the default int value 0.
        assertEquals("Field 'number' should have its default value (0) because constructor was bypassed",
                0, instance.getNumber());
    }

    /**
     * Passing {@code null} to {@code allocateInstance} must result in a {@link JsonIoException}
     * with a message that mentions the word “null”.
     */
    @Test
    public void testAllocateInstanceWithNullClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException when allocating a null class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain the word 'null'",
                    ex.getMessage().contains("null"));
            // The cause should be either IllegalArgumentException or NullPointerException from reflection.
            assertNotNull("JsonIoException should have a cause", ex.getCause());
        }
    }

    /**
     * Allocating an interface (or abstract class) via Unsafe is illegal and the underlying
     * {@code sun.misc.Unsafe} throws an {@link InstantiationException}, wrapped in an
     * {@link InvocationTargetException}. The wrapper {@code Unsafe} must translate this
     * into a {@link JsonIoException} whose cause is the original {@code InstantiationException}.
     */
    @Test
    public void testAllocateInstanceInterfaceThrowsJsonIoExceptionWithCause() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(List.class); // List is an interface
            fail("Expected JsonIoException when allocating an interface");
        } catch (JsonIoException ex) {
            // Verify that the top‑level message mentions the class name
            assertTrue("Message should contain the interface name",
                    ex.getMessage().contains("java.util.List"));

            // The cause should be an InstantiationException
            Throwable cause = ex.getCause();
            assertNotNull("JsonIoException should have a cause", cause);
            assertTrue("Cause should be InstantiationException",
                    cause instanceof InstantiationException);
        }
    }
}
