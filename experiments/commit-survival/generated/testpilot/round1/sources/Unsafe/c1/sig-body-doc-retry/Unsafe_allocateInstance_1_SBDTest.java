package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Unsafe_allocateInstance_1_SBDTest {

    /**
     * A simple class whose constructor throws an exception.
     * If {@code Unsafe.allocateInstance} works correctly it should create an instance
     * without invoking this constructor, therefore no exception should be thrown.
     */
    public static class ThrowingCtor {
        public ThrowingCtor() {
            throw new IllegalStateException("Constructor should not be called");
        }
    }

    @Test
    public void testAllocateInstance() throws Exception {
        Unsafe unsafe = new Unsafe();

        // 1. Normal allocation – constructor must NOT be executed.
        Object instance = unsafe.allocateInstance(ThrowingCtor.class);
        assertNotNull("allocateInstance returned null", instance);
        assertTrue("Returned object is not an instance of ThrowingCtor", instance instanceof ThrowingCtor);

        // 2. Allocation with a null argument – should throw JsonIoException.
        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException when allocating with null class");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the null class name.
            assertTrue("Exception message should contain 'null'",
                    e.getMessage() != null && e.getMessage().contains("null"));
        }
    }
}
