package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Unsafe_allocateInstance_1_SDTest {

    /**
     * Simple class whose constructor will set a flag and assign a non‑default value.
     * The flag allows us to verify that the constructor was *not* executed when
     * Unsafe.allocateInstance is used.
     */
    public static class TestClass {
        static boolean constructorCalled = false;
        int value = 5;               // non‑default value to detect constructor execution

        public TestClass() {
            constructorCalled = true;
            // If the constructor runs, the test should fail.
            throw new AssertionError("Constructor should not be invoked by allocateInstance");
        }
    }

    @Test
    public void testAllocateInstance() throws Exception {
        // Ensure the static flag is reset before the test.
        TestClass.constructorCalled = false;

        // Obtain an Unsafe instance (the library provides a static accessor).
        Unsafe unsafe = Unsafe.getUnsafe();

        // Allocate an instance without invoking the constructor.
        Object raw = unsafe.allocateInstance(TestClass.class);
        assertNotNull("allocateInstance returned null", raw);
        assertTrue("Returned object is not of expected type", raw instanceof TestClass);

        TestClass instance = (TestClass) raw;

        // The constructor must not have been called.
        assertFalse("Constructor was unexpectedly called", TestClass.constructorCalled);

        // Because the constructor was bypassed, fields retain their default values.
        // The 'value' field should be 0 (default for int), not the 5 set in the constructor.
        assertEquals("Field 'value' should have default int value 0", 0, instance.value);

        // Verify that passing a null class results in a NullPointerException.
        try {
            unsafe.allocateInstance(null);
            fail("Expected NullPointerException when class argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
